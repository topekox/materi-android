package id.belajarandroid.restoran

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import coil3.ColorImage
import coil3.annotation.ExperimentalCoilApi
import coil3.compose.AsyncImagePreviewHandler
import coil3.compose.LocalAsyncImagePreviewHandler

private val warna = listOf(
    Color(0xFF7BA7D9),
    Color(0xFFE8B36B),
    Color(0xFF7FB58A),
    Color(0xFFC48BB4)
)

/** Di preview tidak ada server, jadi setiap gambar diganti kotak berwarna. */
@OptIn(ExperimentalCoilApi::class)
@Composable
fun PratinjauGambar(isi: @Composable () -> Unit) {
    val pengganti = AsyncImagePreviewHandler { permintaan ->
        val nomor = permintaan.data.toString().hashCode().mod(warna.size)
        ColorImage(warna[nomor].toArgb(), width = 400, height = 300)
    }
    CompositionLocalProvider(LocalAsyncImagePreviewHandler provides pengganti, content = isi)
}
