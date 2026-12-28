package id.belajarandroid.pinjambukujava;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class FormPinjamTest {

    @Test
    public void namaMinimalTigaHuruf() {
        assertTrue(FormPinjam.namaBenar("Ani"));
        assertFalse(FormPinjam.namaBenar("  A  "));
    }

    @Test
    public void nomorHarusDiawali08() {
        assertTrue(FormPinjam.nomorBenar("0812-3456-7890"));
        assertFalse(FormPinjam.nomorBenar("0215550100"));
        assertFalse(FormPinjam.nomorBenar("0812"));
        assertFalse(FormPinjam.nomorBenar(""));
    }
}
