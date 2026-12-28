package id.belajarandroid.kebun;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.room.Room;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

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
public class KebunRepositoryTest {

    private static final Tanaman KAKTUS = new Tanaman(1, "Kaktus", 21, "", "gambar/1.png");

    @Rule
    public final InstantTaskExecutorRule langsung = new InstantTaskExecutorRule();

    private final MockWebServer server = new MockWebServer();
    private KebunDatabase database;
    private KebunRepository repository;

    @Before
    public void siapkan() throws IOException {
        server.start();
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        SharedPreferences catatan = context.getSharedPreferences("test", Context.MODE_PRIVATE);
        catatan.edit().clear().commit();
        database = Room.inMemoryDatabaseBuilder(context, KebunDatabase.class)
                .allowMainThreadQueries()
                .build();
        // Bukan server.url("/"), karena izin_server.xml hanya mengizinkan 127.0.0.1.
        String alamat = "http://127.0.0.1:" + server.getPort() + "/";
        // Runnable::run mengerjakan semuanya langsung, jadi test tidak perlu menunggu.
        repository = new KebunRepository(KlienKebun.buat(alamat),
                database.tanamanDao(), catatan, Runnable::run);
    }

    @After
    public void bereskan() throws IOException {
        database.close();
        server.shutdown();
    }

    @Test
    public void jawabanServerMasukKeRoom() {
        server.enqueue(new MockResponse().setBody("""
                [{"id":1,"nama":"Kaktus","jarakSiram":21,"catatan":"","gambar":"gambar/1.png"}]"""));

        assertNull(segarkan());
        assertEquals(List.of(KAKTUS), isiRoom());
    }

    @Test
    public void yangDihapusDiServerIkutHilang() {
        database.tanamanDao().tambahSemua(List.of(KAKTUS));
        server.enqueue(new MockResponse().setBody("[]"));

        assertNull(segarkan());
        assertEquals(List.of(), isiRoom());
    }

    @Test
    public void dataLamaTetapAdaSaatServerGagal() {
        database.tanamanDao().tambahSemua(List.of(KAKTUS));
        server.enqueue(new MockResponse().setResponseCode(500));

        assertEquals(Pesan.kode(500), segarkan());
        assertEquals(List.of(KAKTUS), isiRoom());
        assertEquals(0, repository.terakhirDiperbarui());
    }

    @Test
    public void tanamanTanpaNamaDitolakDanDataLamaTetapAda() {
        database.tanamanDao().tambahSemua(List.of(KAKTUS));
        server.enqueue(new MockResponse().setBody("[{\"id\":2,\"jarakSiram\":3}]"));

        assertEquals(Pesan.sumber(R.string.jawaban_aneh), segarkan());
        assertEquals(List.of(KAKTUS), isiRoom());
    }

    private Pesan segarkan() {
        AtomicReference<Pesan> hasil = new AtomicReference<>();
        repository.segarkan(hasil::set);
        return hasil.get();
    }

    private List<Tanaman> isiRoom() {
        AtomicReference<List<Tanaman>> hasil = new AtomicReference<>();
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() ->
                repository.daftar().observeForever(hasil::set));
        return hasil.get();
    }
}
