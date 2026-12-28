package id.belajarandroid.kebun;

import static org.junit.Assert.assertEquals;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;

public class KebunViewModelTest {

    private static final String SATU_TANAMAN = """
            [{"id":1,"nama":"Kaktus","jarakSiram":21,"catatan":"","gambar":"gambar/1.png"}]""";

    @Rule
    public final InstantTaskExecutorRule langsung = new InstantTaskExecutorRule();

    private final MockWebServer server = new MockWebServer();
    private KebunViewModel viewModel;

    @Before
    public void nyalakan() throws IOException {
        server.start();
        viewModel = new KebunViewModel(KlienKebun.buat(server.url("/").toString()));
    }

    @After
    public void matikan() throws IOException {
        server.shutdown();
    }

    @Test
    public void gagalPertamaKaliMenampilkanPesan() throws InterruptedException {
        server.enqueue(new MockResponse().setResponseCode(500));

        viewModel.muat();

        assertEquals(new KeadaanDaftar.Gagal(Pesan.kode(500)), tungguSelesai());
    }

    @Test
    public void batasWaktuHabisMenampilkanPesan() throws InterruptedException {
        viewModel = new KebunViewModel(KlienKebun.buat(server.url("/").toString(), 200));
        server.enqueue(new MockResponse().setBody("[]").setHeadersDelay(1, TimeUnit.SECONDS));

        viewModel.muat();

        assertEquals(new KeadaanDaftar.Gagal(Pesan.sumber(R.string.terlalu_lama)), tungguSelesai());
    }

    @Test
    public void jawabanBukanJsonDikenali() throws InterruptedException {
        server.enqueue(new MockResponse().setBody("<html>Masuk ke Wi-Fi</html>"));

        viewModel.muat();

        assertEquals(new KeadaanDaftar.Gagal(Pesan.sumber(R.string.jawaban_aneh)), tungguSelesai());
    }

    @Test
    public void daftarLamaTidakHilangSaatGagalMenyegarkan() throws InterruptedException {
        server.enqueue(new MockResponse().setBody(SATU_TANAMAN));
        viewModel.muat();
        KeadaanDaftar awal = tungguSelesai();

        server.enqueue(new MockResponse().setResponseCode(500));
        viewModel.muat();

        Menunggu.sampai(viewModel.gagalMenyegarkan(), pesan -> pesan != null);
        assertEquals(awal, viewModel.keadaan().getValue());
    }

    private KeadaanDaftar tungguSelesai() throws InterruptedException {
        return Menunggu.sampai(viewModel.keadaan(), keadaan ->
                keadaan instanceof KeadaanDaftar.Gagal
                        || keadaan instanceof KeadaanDaftar.Berhasil b && !b.menyegarkan());
    }
}
