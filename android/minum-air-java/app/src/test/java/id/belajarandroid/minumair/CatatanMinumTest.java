package id.belajarandroid.minumair;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class CatatanMinumTest {

    @Test
    public void hariYangSamaMelanjutkanHitungan() {
        assertEquals(5, CatatanMinum.gelasUntuk("2026-12-28", "2026-12-28", 5));
    }

    @Test
    public void hariBaruMulaiDariNol() {
        assertEquals(0, CatatanMinum.gelasUntuk("2026-12-29", "2026-12-28", 5));
    }

    @Test
    public void pertamaKaliDibukaNol() {
        assertEquals(0, CatatanMinum.gelasUntuk("2026-12-28", "", 0));
    }
}
