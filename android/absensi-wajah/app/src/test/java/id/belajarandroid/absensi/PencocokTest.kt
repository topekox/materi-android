package id.belajarandroid.absensi

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PencocokTest {
    private val ani = WajahTerdaftar(1, floatArrayOf(1f, 0f, 0f))
    private val budi = WajahTerdaftar(2, floatArrayOf(0f, 1f, 0f))

    @Test
    fun yangPalingMiripDipilih() {
        assertEquals(1L, cocokkan(normal(floatArrayOf(0.9f, 0.2f, 0.1f)), listOf(budi, ani)))
    }

    @Test
    fun orangAsingTidakDikenali() {
        assertNull(cocokkan(floatArrayOf(0f, 0f, 1f), listOf(ani, budi)))
        assertNull(cocokkan(floatArrayOf(1f, 0f, 0f), emptyList()))
    }

    @Test
    fun duaOrangYangSamaMiripnyaTidakDitebak() {
        assertNull(cocokkan(normal(floatArrayOf(1f, 0.95f, 0f)), listOf(ani, budi)))
    }

    @Test
    fun ciriDariWajahLainMengulangHitungan() {
        val pengumpul = PengumpulCiri(jumlah = 2)
        assertNull(pengumpul.tambah(1, ani.ciri))
        assertNull(pengumpul.tambah(2, budi.ciri))
        assertArrayEquals(budi.ciri, pengumpul.tambah(2, budi.ciri), 0.001f)
    }

    @Test
    fun wajahMiringDanBesarDiluruskan() {
        val tujuan = listOf(Titik(38f, 52f), Titik(74f, 52f), Titik(42f, 92f), Titik(70f, 92f))
        // Diputar 90 derajat, diperbesar dua kali, lalu digeser.
        val asal = tujuan.map { Titik(-2 * it.y + 500, 2 * it.x + 30) }
        val (a, b, geserX, geserY) = pelurus(asal, tujuan)
        asal.zip(tujuan) { s, t ->
            assertEquals(t.x, a * s.x - b * s.y + geserX, 0.01f)
            assertEquals(t.y, b * s.x + a * s.y + geserY, 0.01f)
        }
    }
}
