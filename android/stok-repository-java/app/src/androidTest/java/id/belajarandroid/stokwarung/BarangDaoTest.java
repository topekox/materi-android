package id.belajarandroid.stokwarung;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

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
    public void kategoriYangSamaDipakaiLagi() {
        dao.simpan(new Barang(0, "Kopi", 12_000, 2, null), "Minuman");
        dao.simpan(new Barang(0, "Teh", 8_000, 4, null), "minuman");

        List<KategoriJumlah> kategori = ambil(dao.kategori());
        assertEquals(1, kategori.size());
        assertEquals("Minuman", kategori.get(0).nama());
        assertEquals(2, kategori.get(0).jumlah());
    }

    @Test
    public void barangTetapAdaSetelahKategorinyaDihapus() {
        dao.simpan(new Barang(0, "Kopi", 12_000, 2, null), "Minuman");
        dao.hapusKategori(ambil(dao.kategori()).get(0).id());

        List<BarangLengkap> daftar = ambil(dao.cari("", false));
        assertEquals(1, daftar.size());
        assertNull(daftar.get(0).kategori());
    }

    @Test
    public void barangBisaKembaliWalaupunKategorinyaHilang() {
        dao.simpan(new Barang(0, "Kopi", 12_000, 2, null), "Minuman");
        Barang kopi = ambil(dao.cari("", false)).get(0).barang();
        dao.hapus(kopi);
        dao.hapusKategori(kopi.kategoriId());
        dao.kembalikan(kopi);

        assertEquals(kopi.denganKategori(null), ambil(dao.cari("kopi", false)).get(0).barang());
    }

    @Test
    public void urutanStokPalingSedikit() {
        dao.simpan(new Barang(0, "Beras", 75_000, 8, null), "");
        dao.simpan(new Barang(0, "Sabun", 4_500, 3, null), "");

        assertEquals("Beras", ambil(dao.cari("", false)).get(0).barang().nama());
        assertEquals("Sabun", ambil(dao.cari("", true)).get(0).barang().nama());
    }

    private static <T> T ambil(LiveData<T> data) {
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> data.observeForever(nilai -> { }));
        return data.getValue();
    }
}
