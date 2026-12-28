package id.belajarandroid.stokwarung;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.lifecycle.LiveData;
import androidx.room.Room;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

@RunWith(AndroidJUnit4.class)
public class BarangDaoTest {

    /** Membuat LiveData langsung memberikan nilainya, tanpa menunggu thread lain. */
    @Rule
    public final InstantTaskExecutorRule langsung = new InstantTaskExecutorRule();

    private StokDatabase database;
    private BarangDao dao;

    @Before
    public void buka() {
        database = Room.inMemoryDatabaseBuilder(
                        InstrumentationRegistry.getInstrumentation().getTargetContext(),
                        StokDatabase.class)
                .allowMainThreadQueries()
                .build();
        dao = database.barangDao();
    }

    @After
    public void tutup() {
        database.close();
    }

    @Test
    public void tambahUbahHapus() {
        long id = dao.tambah(new Barang(0, "Kopi", 12_000, 2));
        assertEquals(List.of(new Barang(id, "Kopi", 12_000, 2)), ambil(dao.cari("")));

        Barang baru = new Barang(id, "Kopi susu", 13_000, 5);
        dao.ubah(baru);
        assertEquals(List.of(baru), ambil(dao.cari("KOPI")));
        assertEquals(65_000L, (long) ambil(dao.nilaiStok()));

        dao.hapus(baru);
        assertTrue(ambil(dao.cari("")).isEmpty());
    }

    @Test
    public void stokTidakPernahMinus() {
        long id = dao.tambah(new Barang(0, "Gula", 17_500, 1));
        dao.ubahStok(id, -1);
        dao.ubahStok(id, -1);
        assertEquals(0, ambil(dao.cari("")).get(0).stok());
    }

    private static <T> T ambil(LiveData<T> data) {
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> data.observeForever(nilai -> { }));
        return data.getValue();
    }
}
