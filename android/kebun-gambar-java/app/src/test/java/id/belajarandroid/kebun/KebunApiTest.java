package id.belajarandroid.kebun;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.util.List;

import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import retrofit2.Response;

public class KebunApiTest {

    private final MockWebServer server = new MockWebServer();
    private KebunApi api;

    @Before
    public void nyalakan() throws IOException {
        server.start();
        api = KlienKebun.buat(server.url("/").toString());
    }

    @After
    public void matikan() throws IOException {
        server.shutdown();
    }

    @Test
    public void jsonMenjadiObjek() throws Exception {
        server.enqueue(new MockResponse().setBody("""
                [{"id":1,"nama":"Kaktus","jarakSiram":21,"catatan":"","gambar":"gambar/1.png"}]"""));

        List<Tanaman> daftar = api.semua().execute().body();

        assertEquals(List.of(new Tanaman(1, "Kaktus", 21, "", "gambar/1.png")), daftar);
        assertEquals("/tanaman", server.takeRequest().getPath());
    }

    @Test
    public void kode500BukanException() throws IOException {
        server.enqueue(new MockResponse().setResponseCode(500));

        Response<List<Tanaman>> jawaban = api.semua().execute();

        assertFalse(jawaban.isSuccessful());
        assertEquals(500, jawaban.code());
    }

    @Test
    public void ubahMengirimPutDenganJson() throws Exception {
        server.enqueue(new MockResponse().setBody("{}"));

        api.ubah(7, new TanamanKiriman("Teh", 3, "")).execute();

        RecordedRequest permintaan = server.takeRequest();
        assertEquals("PUT", permintaan.getMethod());
        assertEquals("/tanaman/7", permintaan.getPath());
        assertEquals("{\"nama\":\"Teh\",\"jarakSiram\":3,\"catatan\":\"\"}",
                permintaan.getBody().readUtf8());
    }
}
