package id.belajarandroid.patungan;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class PatunganTest {

    @Test
    public void tagihanDibagiRata() {
        HasilPatungan hasil = Patungan.hitung(90_000, 0, 3, 1);

        assertEquals(30_000, hasil.perOrang());
    }

    @Test
    public void biayaLayananIkutDibagi() {
        HasilPatungan hasil = Patungan.hitung(100_000, 10, 2, 1);

        assertEquals(new HasilPatungan(110_000, 2, 55_000, 0), hasil);
    }

    @Test
    public void uangnyaTidakBolehKurang() {
        HasilPatungan hasil = Patungan.hitung(100_000, 0, 3, 1);

        assertEquals(33_334, hasil.perOrang());
        assertEquals(2, hasil.lebih());
    }

    @Test
    public void dibulatkanKeAtasKeLimaRatus() {
        assertEquals(33_500, Patungan.hitung(100_000, 0, 3, 500).perOrang());
        assertEquals("yang sudah pas tidak dinaikkan",
                30_000, Patungan.hitung(90_000, 0, 3, 500).perOrang());
    }

    @Test
    public void jumlahOrangNolDitolak() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> Patungan.hitung(100_000, 0, 0, 1));

        assertEquals("Jumlah orang minimal 1, bukan 0", e.getMessage());
    }

    /** Aturan umum: iurannya selalu cukup, dan lebihnya selalu kurang dari satu rupiah per orang. */
    @Test
    public void iuranSelaluCukup() {
        for (long tagihan = 1; tagihan <= 2_000; tagihan++) {
            for (int orang = 1; orang <= 50; orang++) {
                HasilPatungan hasil = Patungan.hitung(tagihan, 5, orang, 1);
                String kasus = tagihan + " dibagi " + orang;

                assertTrue(kasus, hasil.perOrang() * orang >= hasil.total());
                assertTrue(kasus, hasil.lebih() < orang);
            }
        }
    }
}
