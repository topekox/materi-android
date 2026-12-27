package id.belajarandroid.album

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

/** Tempat kamera menaruh hasilnya. Satu file cukup, karena langsung disalin ke album. */
fun Context.berkasKamera(): File =
    File(cacheDir, "kamera/hasil.jpg").apply { parentFile?.mkdirs() }

/** Alamat yang boleh dibuka aplikasi lain, selama kita mengizinkannya. */
fun Context.alamatBersama(berkas: File): Uri =
    FileProvider.getUriForFile(this, "$packageName.berkas", berkas)

fun Context.bagikan(foto: Foto) {
    val alamat = alamatBersama(berkasFoto(foto.id))
    val kirim = Intent(Intent.ACTION_SEND)
        .setType("image/jpeg")
        .putExtra(Intent.EXTRA_STREAM, alamat)
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    // Tanpa ini, lembar bagikan tidak boleh membaca foto untuk pratinjaunya.
    kirim.clipData = ClipData.newRawUri(null, alamat)
    if (foto.keterangan.isNotBlank()) kirim.putExtra(Intent.EXTRA_TEXT, foto.keterangan)
    startActivity(Intent.createChooser(kirim, null))
}
