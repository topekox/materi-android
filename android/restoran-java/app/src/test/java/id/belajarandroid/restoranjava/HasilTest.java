package id.belajarandroid.restoranjava;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.util.List;

import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.SocketPolicy;

public class HasilTest {

    private static final String JAWABAN = """
            {"id":"p1","nomor":1,"meja":4,"item":[{"menuId":1,"nama":"Nasi Goreng",
            "harga":25000,"jumlah":2,"catatan":""}],"total":50000,"status":"BARU","dibuat":1000}""";
    private static final PesananBaru KIRIMAN =
            new PesananBaru("permintaan-1", 4, List.of(new PesananBaru.Item(1, 2, "")));

    private final MockWebServer server = new MockWebServer();

    @Before
    public void nyalakan() throws IOException {
        server.start();
    }

    @After
    public void matikan() throws IOException {
        server.shutdown();
    }

    @Test
    public void pesananTerkirimDanTerbaca() throws InterruptedException {
        Hasil<Pesanan> hasil = pesan(new MockResponse().setResponseCode(201).setBody(JAWABAN));

        assertTrue(hasil instanceof Hasil.Berhasil<Pesanan> b
                && b.data().total() == 50_000 && b.data().status() == Status.BARU);
        assertNull(hasil.masalah());
        assertEquals("{\"idPermintaan\":\"permintaan-1\",\"meja\":4,"
                        + "\"item\":[{\"menuId\":1,\"jumlah\":2,\"catatan\":\"\"}]}",
                server.takeRequest().getBody().readUtf8());
    }

    @Test
    public void jawaban4xxBerartiDitolak() {
        Hasil<Pesanan> hasil = pesan(new MockResponse().setResponseCode(409)
                .setBody("{\"pesan\":\"Sate Ayam sudah habis\"}"));

        assertEquals(new Hasil.Ditolak<Pesanan>(409, Pesan.server("Sate Ayam sudah habis")), hasil);
    }

    @Test
    public void selainItuTidakPasti() {
        assertTidakPasti(new MockResponse().setResponseCode(500));
        assertTidakPasti(new MockResponse().setBody("<html>Halaman login Wi-Fi</html>"));
        assertTidakPasti(new MockResponse().setSocketPolicy(SocketPolicy.DISCONNECT_AFTER_REQUEST));
    }

    private void assertTidakPasti(MockResponse jawaban) {
        assertTrue(pesan(jawaban) instanceof Hasil.TidakPasti<Pesanan>);
    }

    private Hasil<Pesanan> pesan(MockResponse jawaban) {
        server.enqueue(jawaban);
        return Hasil.dari(KlienRestoran.buat(server.url("/").toString()).pesan(KIRIMAN));
    }
}
