package id.belajarandroid.kebun;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;

public class FormulirViewModelTest {

    private static final TanamanKiriman TEH = new TanamanKiriman("Teh", 3, "");

    @Rule
    public final InstantTaskExecutorRule langsung = new InstantTaskExecutorRule();

    private final MockWebServer server = new MockWebServer();
    private FormulirViewModel viewModel;

    @Before
    public void nyalakan() throws IOException {
        server.start();
        viewModel = new FormulirViewModel(KlienKebun.buat(server.url("/").toString()));
    }

    @After
    public void matikan() throws IOException {
        server.shutdown();
    }

    @Test
    public void pesanDariServerDitampilkan() throws InterruptedException {
        server.enqueue(new MockResponse().setResponseCode(409)
                .setBody("{\"pesan\":\"Sudah ada tanaman bernama Teh.\"}"));

        viewModel.simpan(0, TEH);

        Pesan pesan = Menunggu.sampai(viewModel.galat(), p -> p != null);
        assertEquals("Sudah ada tanaman bernama Teh.", pesan.dariServer());
    }

    @Test
    public void jawabanGagalTanpaJsonTetapPunyaPesan() throws InterruptedException {
        server.enqueue(new MockResponse().setResponseCode(502).setBody("<html>Bad Gateway</html>"));

        viewModel.simpan(0, TEH);

        assertEquals(Pesan.kode(502), Menunggu.sampai(viewModel.galat(), p -> p != null));
    }

    @Test
    public void menghapusYangSudahTidakAdaDianggapBerhasil() throws InterruptedException {
        server.enqueue(new MockResponse().setResponseCode(404));

        viewModel.hapus(9);

        Menunggu.sampai(viewModel.selesai(), selesai -> selesai);
        assertNull(viewModel.galat().getValue());
    }

    @Test
    public void ketukanKeduaTidakMengirimLagi() throws InterruptedException {
        server.enqueue(new MockResponse().setBody("{}")
                .setHeadersDelay(300, TimeUnit.MILLISECONDS));

        viewModel.simpan(0, TEH);
        viewModel.simpan(0, TEH);

        Menunggu.sampai(viewModel.selesai(), selesai -> selesai);
        assertEquals(1, server.getRequestCount());
    }
}
