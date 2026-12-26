package id.belajarandroid.toko

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.core.net.toUri

fun Context.bukaTelepon(nomor: String) {
    val intent = Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", nomor, null))
    bukaDenganAman(intent)
}

fun Context.tulisEmail(alamat: String, subjek: String, isi: String) {
    val intent = Intent(Intent.ACTION_SENDTO).apply {
        data = "mailto:".toUri()
        putExtra(Intent.EXTRA_EMAIL, arrayOf(alamat))
        putExtra(Intent.EXTRA_SUBJECT, subjek)
        putExtra(Intent.EXTRA_TEXT, isi)
    }
    bukaDenganAman(intent)
}

fun Context.bukaSitus(url: String) {
    bukaDenganAman(Intent(Intent.ACTION_VIEW, url.toUri()))
}

fun Context.bagikanTeks(teks: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, teks)
    }
    startActivity(Intent.createChooser(intent, null))
}

private fun Context.bukaDenganAman(intent: Intent) {
    try {
        startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(this, R.string.aplikasi_tidak_ada, Toast.LENGTH_SHORT).show()
    }
}
