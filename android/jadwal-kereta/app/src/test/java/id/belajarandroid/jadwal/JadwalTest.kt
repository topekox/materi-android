package id.belajarandroid.jadwal

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class JadwalTest {
    @Test
    fun saringanKelasHanyaMenampilkanKelasItu() {
        val hasil = saring(contohJadwal, Saringan.BISNIS, emptySet())

        assertEquals(13, hasil.size)
        assertTrue(hasil.all { it.kelas == Kelas.BISNIS })
    }

    @Test
    fun saringanFavoritMengikutiId() {
        val hasil = saring(contohJadwal, Saringan.FAVORIT, setOf(3, 40))

        assertEquals(listOf(3, 40), hasil.map { it.id })
        assertTrue(hasil.all { it.favorit })
    }

    @Test
    fun idTidakAdaYangSama() {
        assertEquals(contohJadwal.size, contohJadwal.map { it.id }.toSet().size)
    }
}
