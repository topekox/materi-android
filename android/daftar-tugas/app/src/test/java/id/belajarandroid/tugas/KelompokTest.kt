package id.belajarandroid.tugas

import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Test

private const val JAM = 3_600_000L

/** 28 Desember 2026, 12.00 UTC. */
private const val SIANG = 1_798_459_200_000

class KelompokTest {
    private val utc = TimeZone.getTimeZone("UTC")

    @Test
    fun setiapTugasMasukKelompokYangTepat() {
        val daftar = listOf(
            Tugas(1, "selesai", tenggat = SIANG - JAM, selesai = true),
            Tugas(2, "bebas"),
            Tugas(3, "besok", tenggat = SIANG + 12 * JAM),
            Tugas(4, "malam ini", tenggat = SIANG + 11 * JAM),
            Tugas(5, "tepat sekarang", tenggat = SIANG)
        )

        val hasil = kelompokkan(daftar, SIANG, utc)

        assertEquals(Kelompok.entries.toList(), hasil.keys.toList())
        assertEquals(listOf(5L, 4L, 3L, 2L, 1L), hasil.values.flatten().map { it.id })
    }

    @Test
    fun kelompokKosongTidakTampil() {
        assertEquals(emptySet<Kelompok>(), kelompokkan(emptyList(), SIANG, utc).keys)
    }
}
