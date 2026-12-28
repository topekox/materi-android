package id.belajarandroid.halojava;

import static org.junit.Assert.assertEquals;

import java.time.LocalDate;
import org.junit.Test;

public class AcaraTest {

    private final Acara kemerdekaan = new Acara("Hari Kemerdekaan", 8, 17);

    @Test
    public void sebelumDanSaatAcara() {
        assertEquals("2 hari lagi menuju Hari Kemerdekaan", kemerdekaan.keterangan(LocalDate.of(2026, 8, 15)));
        assertEquals("Besok Hari Kemerdekaan", kemerdekaan.keterangan(LocalDate.of(2026, 8, 16)));
        assertEquals("Hari ini Hari Kemerdekaan!", kemerdekaan.keterangan(LocalDate.of(2026, 8, 17)));
    }

    @Test
    public void setelahLewatMemakaiTahunDepan() {
        assertEquals(364, kemerdekaan.sisaHari(LocalDate.of(2026, 8, 18)));
    }
}
