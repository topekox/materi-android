package id.belajarandroid.album

import android.content.Context
import android.graphics.Bitmap
import coil3.ImageLoader
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.request.allowHardware
import coil3.size.Precision
import coil3.toBitmap
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Sisi terpanjang foto yang disimpan. Cukup tajam untuk layar HP. */
const val SISI_TERPANJANG = 2048

interface BerkasFoto {
    /** Menyalin gambar dari [sumber] ke folder album. false kalau gambarnya tidak bisa dibaca. */
    suspend fun simpan(id: String, sumber: String): Boolean
    suspend fun hapusSelain(id: Set<String>)
}

class BerkasFotoLokal @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val pembaca: ImageLoader
) : BerkasFoto {
    override suspend fun simpan(id: String, sumber: String): Boolean {
        val permintaan = ImageRequest.Builder(context)
            .data(sumber)
            .size(SISI_TERPANJANG)
            .precision(Precision.INEXACT) // Foto kecil tidak diperbesar.
            .allowHardware(false) // Pikselnya perlu dibaca untuk ditulis ke file.
            .memoryCachePolicy(CachePolicy.DISABLED)
            .build()
        // Coil sekaligus meluruskan foto yang diputar oleh kamera.
        val hasil = pembaca.execute(permintaan) as? SuccessResult ?: return false
        return tulis(hasil.image.toBitmap(), context.berkasFoto(id))
    }

    private suspend fun tulis(bitmap: Bitmap, tujuan: File): Boolean =
        withContext(Dispatchers.IO) {
            try {
                tujuan.parentFile?.mkdirs()
                tujuan.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it) }
            } catch (_: IOException) {
                tujuan.delete() // Misalnya memori penuh: jangan tinggalkan file setengah jadi.
                false
            }
        }

    override suspend fun hapusSelain(id: Set<String>) = withContext(Dispatchers.IO) {
        context.folderFoto().listFiles().orEmpty()
            .filter { it.nameWithoutExtension !in id }
            .forEach { it.delete() }
    }
}

private fun Context.folderFoto() = File(filesDir, "foto")

fun Context.berkasFoto(id: String) = File(folderFoto(), "$id.jpg")
