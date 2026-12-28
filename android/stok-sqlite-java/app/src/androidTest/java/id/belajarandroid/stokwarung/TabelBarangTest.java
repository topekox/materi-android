package id.belajarandroid.stokwarung;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import android.database.sqlite.SQLiteConstraintException;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

@RunWith(AndroidJUnit4.class)
public class TabelBarangTest {

    private StokHelper helper;
    private TabelBarang tabel;

    @Before
    public void buka() {
        helper = new StokHelper(
                InstrumentationRegistry.getInstrumentation().getTargetContext(), null);
        tabel = new TabelBarang(helper);
    }

    @After
    public void tutup() {
        helper.close();
    }

    @Test
    public void tambahUbahHapus() {
        long id = tabel.tambah(new Barang(0, "Kopi", 12_000, 2));
        assertEquals(List.of(new Barang(id, "Kopi", 12_000, 2)), tabel.cari(""));

        tabel.ubah(new Barang(id, "Kopi susu", 13_000, 5));
        assertEquals(List.of(new Barang(id, "Kopi susu", 13_000, 5)), tabel.cari(""));
        assertEquals(65_000, tabel.nilaiStok());

        tabel.hapus(new Barang(id, "", 0, 0));
        assertTrue(tabel.cari("").isEmpty());
        assertEquals(0, tabel.nilaiStok());
    }

    @Test
    public void stokTidakPernahMinus() {
        Barang barang = new Barang(7, "Gula", 17_500, 1);
        tabel.tambah(barang);
        tabel.ubahStok(barang, -1);
        tabel.ubahStok(barang, -1);
        assertEquals(0, tabel.cari("gula").get(0).stok());
    }

    @Test
    public void kataPencarianTidakDianggapSql() {
        tabel.tambah(new Barang(0, "Sabun", 4_500, 3));
        assertTrue(tabel.cari("' OR '1'='1").isEmpty());
        assertTrue(tabel.cari("%").isEmpty());
        assertEquals(1, tabel.cari("SAB").size());
    }

    @Test
    public void gagalSatuBatalSemua() {
        List<Barang> daftar = List.of(
                new Barang(1, "Beras", 75_000, 8),
                new Barang(1, "Id yang sama", 0, 0));
        assertThrows(SQLiteConstraintException.class, () -> tabel.tambahSemua(daftar));
        assertTrue(tabel.cari("").isEmpty());
    }
}
