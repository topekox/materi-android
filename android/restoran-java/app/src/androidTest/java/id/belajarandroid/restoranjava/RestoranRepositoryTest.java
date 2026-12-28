package id.belajarandroid.restoranjava;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.lifecycle.LiveData;
import androidx.room.Room;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.google.gson.Gson;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;

@RunWith(AndroidJUnit4.class)
public class RestoranRepositoryTest {

    private static final Hidangan NASI =
            new Hidangan(1, "Nasi Goreng", "", "Makanan", 25_000, "/gambar/nasi-goreng.png", true);
    private static final Hidangan TEH =
            new Hidangan(5, "Es Teh", "", "Minuman", 6_000, "/gambar/es-teh.png", true);
    private static final Pesanan PESANAN = new Pesanan("p1", 1, 4,
            List.of(new Pesanan.Item(1, "Nasi Goreng", 25_000, 2, "")), 50_000, Status.BARU, 1_000);

    @Rule
    public final InstantTaskExecutorRule langsung = new InstantTaskExecutorRule();

    private final MockWebServer server = new MockWebServer();
    private RestoranDatabase database;
    private RestoranDao dao;
    private RestoranRepository repository;

    @Before
    public void siapkan() throws IOException {
        server.start();
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        database = Room.inMemoryDatabaseBuilder(context, RestoranDatabase.class)
                .allowMainThreadQueries()
                .build();
        dao = database.dao();
        dao.gantiMenu(List.of(NASI, TEH));
        // Bukan server.url("/"), karena izin_server.xml hanya mengizinkan 127.0.0.1.
        RestoranApi api = KlienRestoran.buat("http://127.0.0.1:" + server.getPort());
        // Runnable::run mengerjakan semuanya langsung, jadi test tidak perlu menunggu.
        repository = new RestoranRepository(api, dao, Runnable::run, Runnable::run);
    }

    @After
    public void bereskan() throws IOException {
        database.close();
        server.shutdown();
    }

    @Test
    public void pesananDiterimaMengosongkanKeranjang() {
        isiKeranjang();
        jawab(201, PESANAN);

        assertEquals(new Hasil.Berhasil<>(PESANAN), pesan(4));

        assertTrue(dao.isiKeranjang().isEmpty());
        assertNull(dao.pengiriman());
        assertEquals(List.of(PESANAN), ambil(dao.semuaPesanan()));
    }

    @Test
    public void pesananDitolakMembukaKunci() {
        isiKeranjang();
        jawab(409, new Galat("Nasi Goreng sudah habis"));

        assertTrue(pesan(4) instanceof Hasil.Ditolak<Pesanan>);

        assertNull(dao.pengiriman());
        assertEquals(1, dao.isiKeranjang().size());
    }

    @Test
    public void tanpaJawabanDikirimUlangDenganIsiYangSama() throws InterruptedException {
        isiKeranjang();
        server.enqueue(new MockResponse().setResponseCode(500));
        assertTrue(pesan(4) instanceof Hasil.TidakPasti<Pesanan>);

        // Selama terkunci, isinya tidak bisa diubah dan meja baru diabaikan.
        repository.ubahJumlah(1, 1);
        repository.ubahCatatan(1, "Pedas");
        jawab(201, PESANAN);
        pesan(9);

        assertEquals(server.takeRequest().getBody().readUtf8(),
                server.takeRequest().getBody().readUtf8());
        assertNull(dao.pengiriman());
    }

    @Test
    public void setiapPesananBaruMemakaiIdBaru() throws InterruptedException {
        for (int i = 0; i < 2; i++) {
            isiKeranjang();
            jawab(201, PESANAN);
            pesan(4);
        }

        assertNotEquals(server.takeRequest().getBody().readUtf8(),
                server.takeRequest().getBody().readUtf8());
    }

    @Test
    public void keranjangKosongTidakDikirim() {
        assertNull(pesan(4));

        assertEquals(0, server.getRequestCount());
        assertNull(dao.pengiriman());
    }

    @Test
    public void jumlahDibatasiDanMenuYangHilangIkutKeluar() {
        repository.ubahJumlah(1, 25);
        repository.ubahJumlah(5, 1);
        assertEquals(20, dao.item(1).jumlah());

        jawab(200, List.of(NASI));
        repository.segarkanMenu(hasil -> { });

        assertNull(dao.item(5));
        repository.ubahJumlah(1, -20);
        assertTrue(dao.isiKeranjang().isEmpty());
    }

    @Test
    public void pesananYangTidakAdaDiServerIkutDihapus() {
        dao.simpanPesanan(PESANAN);
        jawab(404, new Galat("Pesanan tidak ditemukan"));

        repository.segarkanPesanan("p1", hasil -> { });

        assertNull(ambil(dao.pesanan("p1")));
    }

    private record Galat(String pesan) {
    }

    private void isiKeranjang() {
        repository.ubahJumlah(1, 2);
    }

    private void jawab(int kode, Object isi) {
        server.enqueue(new MockResponse().setResponseCode(kode).setBody(new Gson().toJson(isi)));
    }

    private Hasil<Pesanan> pesan(int meja) {
        AtomicReference<Hasil<Pesanan>> hasil = new AtomicReference<>();
        repository.pesan(meja, hasil::set);
        return hasil.get();
    }

    private static <T> T ambil(LiveData<T> data) {
        InstrumentationRegistry.getInstrumentation().runOnMainSync(
                () -> data.observeForever(nilai -> { }));
        return data.getValue();
    }
}
