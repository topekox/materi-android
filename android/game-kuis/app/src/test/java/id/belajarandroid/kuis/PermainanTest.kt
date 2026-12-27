package id.belajarandroid.kuis

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PermainanTest {
    private val permainan = Permainan(List(2) { soalUji(it) })

    @Test
    fun jawabanBenarMendapatBonusWaktu() {
        assertEquals(100 + 5 * 9, permainan.jawab(pilihan = 1, sisaDetik = 9).skor)
        assertEquals(0, permainan.jawab(pilihan = 0, sisaDetik = 9).skor)
        assertEquals(0, permainan.jawab(pilihan = null, sisaDetik = 0).skor)
    }

    @Test
    fun ketukanKeduaDiabaikan() {
        val dijawab = permainan.jawab(pilihan = 0, sisaDetik = 9)
        assertEquals(dijawab, dijawab.jawab(pilihan = 1, sisaDetik = 8))
    }

    @Test
    fun tidakBisaMelewatiSoal() {
        assertEquals(permainan, permainan.lanjut())
    }

    @Test
    fun selesaiSetelahSoalTerakhir() {
        val akhir = permainan.jawab(1, 0).lanjut().jawab(0, 0).lanjut()
        assertTrue(akhir.selesai)
        assertNull(akhir.soalSekarang)
        assertEquals(1, akhir.jumlahBenar)
    }

    @Test
    fun kunciTetapBenarSetelahDiacak() {
        repeat(50) { i ->
            val hasil = List(20) { soalUji(it) }.acak(JUMLAH_SOAL, Random(i))
            assertEquals(JUMLAH_SOAL, hasil.distinctBy { it.id }.size)
            hasil.forEach { assertEquals("benar", it.pilihan[it.kunci]) }
        }
    }

    /** Batas ini juga tertulis di database.rules.json. */
    @Test
    fun skorTertinggiSamaDenganBatasDiRules() {
        val sempurna = (1..JUMLAH_SOAL).fold(Permainan(List(JUMLAH_SOAL) { soalUji(it) })) { p, _ ->
            p.jawab(pilihan = 1, sisaDetik = DETIK_PER_SOAL).lanjut()
        }
        assertEquals(1750, sempurna.skor)
    }
}
