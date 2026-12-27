package id.belajarandroid.bukutamu

import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import androidx.annotation.RequiresApi
import java.io.ByteArrayOutputStream
import java.io.IOException
import kotlin.math.max
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

const val SISI_FOTO = 512

/** Mengubah foto pilihan pengguna menjadi JPEG kecil. null kalau tidak bisa dibuka. */
suspend fun ContentResolver.kecilkanFoto(uri: Uri): ByteArray? = withContext(Dispatchers.IO) {
    try {
        val bitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            bacaModern(uri)
        } else {
            bacaLama(uri)
        }
        bitmap?.let {
            ByteArrayOutputStream().apply { it.compress(Bitmap.CompressFormat.JPEG, 85, this) }
                .toByteArray()
        }
    } catch (_: IOException) {
        null
    }
}

@RequiresApi(Build.VERSION_CODES.P)
private fun ContentResolver.bacaModern(uri: Uri): Bitmap =
    ImageDecoder.decodeBitmap(ImageDecoder.createSource(this, uri)) { decoder, info, _ ->
        val terpanjang = max(info.size.width, info.size.height)
        if (terpanjang > SISI_FOTO) {
            decoder.setTargetSize(
                max(1, info.size.width * SISI_FOTO / terpanjang),
                max(1, info.size.height * SISI_FOTO / terpanjang)
            )
        }
        decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
    }

/** Android 8.1 ke bawah. Foto yang diputar kamera bisa tampil miring. */
private fun ContentResolver.bacaLama(uri: Uri): Bitmap? {
    val ukuran = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, ukuran) }

    val pilihan = BitmapFactory.Options().apply {
        inSampleSize = max(1, max(ukuran.outWidth, ukuran.outHeight) / SISI_FOTO)
    }
    return openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, pilihan) }
}
