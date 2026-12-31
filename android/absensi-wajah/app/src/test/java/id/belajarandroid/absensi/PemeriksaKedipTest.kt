package id.belajarandroid.absensi

import org.junit.Assert.assertEquals
import org.junit.Test

class PemeriksaKedipTest {
    private val pemeriksa = PemeriksaKedip()
    private val wajah = Wajah(id = 1, lebar = 0.5f, tengahX = 0.5f, tengahY = 0.5f, menoleh = 0f, miring = 0f, mataTerbuka = 0.9f)
    private val terpejam = wajah.copy(mataTerbuka = 0.1f)
    private var waktu = 0L

    private fun lihat(vararg semua: Wajah, jeda: Long = 100): Petunjuk {
        waktu += jeda
        return pemeriksa.periksa(semua.toList(), waktu)
    }

    @Test
    fun kedipanDiterima() {
        assertEquals(Petunjuk.BERKEDIP, lihat(wajah))
        assertEquals(Petunjuk.BERKEDIP, lihat(terpejam))
        assertEquals(Petunjuk.SELESAI, lihat(wajah))
    }

    @Test
    fun fotoYangDiamTidakPernahSelesai() {
        repeat(100) { assertEquals(Petunjuk.BERKEDIP, lihat(wajah)) }
    }

    @Test
    fun memejamkanMataTerlaluLamaBukanKedipan() {
        lihat(wajah)
        lihat(terpejam)
        assertEquals(Petunjuk.BUKA_MATA, lihat(wajah, jeda = 2_000))
        assertEquals(Petunjuk.BERKEDIP, lihat(wajah))
    }

    @Test
    fun bergantiOrangDiTengahMengulangDariAwal() {
        lihat(wajah)
        lihat(terpejam)
        assertEquals(Petunjuk.BERKEDIP, lihat(wajah.copy(id = 2)))
        assertEquals(Petunjuk.BERKEDIP, lihat(terpejam.copy(id = 2)))
        assertEquals(Petunjuk.SELESAI, lihat(wajah.copy(id = 2)))
    }

    @Test
    fun wajahYangHilangMengulangDariAwal() {
        lihat(wajah)
        lihat(terpejam)
        assertEquals(Petunjuk.CARI, lihat())
        assertEquals(Petunjuk.BERKEDIP, lihat(wajah))
    }

    @Test
    fun posisiYangSalahDiberiPetunjuk() {
        assertEquals(Petunjuk.SATU_ORANG, lihat(wajah, wajah.copy(id = 2)))
        assertEquals(Petunjuk.MENDEKAT, lihat(wajah.copy(lebar = 0.1f)))
        assertEquals(Petunjuk.KE_TENGAH, lihat(wajah.copy(tengahX = 0.8f)))
        assertEquals(Petunjuk.HADAP_DEPAN, lihat(wajah.copy(menoleh = -30f)))
        assertEquals(Petunjuk.HADAP_DEPAN, lihat(wajah.copy(mataTerbuka = null)))
        assertEquals(Petunjuk.BUKA_MATA, lihat(terpejam))
    }
}
