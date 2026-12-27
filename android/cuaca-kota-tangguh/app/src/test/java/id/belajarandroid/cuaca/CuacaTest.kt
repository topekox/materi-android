package id.belajarandroid.cuaca

import java.text.SimpleDateFormat
import java.util.Locale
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

    @Test
    fun waktuDiperbarui() {
        val pagi = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).parse("2026-12-27 07:05")!!.time
        val jam = 60 * 60 * 1_000L
        assertEquals("Diperbarui 07.05", tulisDiperbarui(pagi, sekarang = pagi + 5 * jam))
        assertEquals("Diperbarui 27 Des, 07.05", tulisDiperbarui(pagi, sekarang = pagi + 24 * jam))
    }

    @Test
    fun perkiraanBisaDisimpanSebagaiTeks() {
        val asli = listOf(Perkiraan("Senin", 31), Perkiraan("Selasa", 29))
        val teks = PengubahPerkiraan.keTeks(asli)
        assertEquals(asli, PengubahPerkiraan.keDaftar(teks))
    }
}
