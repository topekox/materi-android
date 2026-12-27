package id.belajarandroid.cuaca

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import id.belajarandroid.cuaca.ui.theme.WarnaGelap
import id.belajarandroid.cuaca.ui.theme.WarnaTerang
import org.junit.Assert.assertTrue
import org.junit.Test

class KontrasWarnaTest {
    private fun kontras(a: Color, b: Color): Float {
        val terang = maxOf(a.luminance(), b.luminance())
        val gelap = minOf(a.luminance(), b.luminance())
        return (terang + 0.05f) / (gelap + 0.05f)
    }

    private fun periksa(warna: ColorScheme) {
        val pasangan = mapOf(
            "primary" to (warna.primary to warna.onPrimary),
            "primaryContainer" to (warna.primaryContainer to warna.onPrimaryContainer),
            "secondaryContainer" to (warna.secondaryContainer to warna.onSecondaryContainer),
            "surface" to (warna.surface to warna.onSurface),
            "kartu" to (warna.surfaceContainerHighest to warna.onSurfaceVariant),
            "tertiary di surface" to (warna.surface to warna.tertiary)
        )
        for ((nama, isi) in pasangan) {
            val nilai = kontras(isi.first, isi.second)
            assertTrue("$nama hanya $nilai", nilai >= 4.5f)
        }
    }

    @Test
    fun temaTerangMudahDibaca() = periksa(WarnaTerang)

    @Test
    fun temaGelapMudahDibaca() = periksa(WarnaGelap)
}
