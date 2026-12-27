package id.belajarandroid.cuaca

import org.junit.Assert.assertEquals
import org.junit.Test

class CuacaTest {
    @Test
    fun kodeMenjadiTulisan() {
        assertEquals("Cerah", tulisKeadaan(0))
        assertEquals("Gerimis", tulisKeadaan(53))
        assertEquals("Hujan petir", tulisKeadaan(95))
        assertEquals("Tidak diketahui", tulisKeadaan(1000))
    }

    @Test
    fun tanggalMenjadiNamaHari() = assertEquals("Minggu", namaHari("2026-12-27"))
}
