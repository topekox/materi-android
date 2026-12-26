package id.belajarandroid.kontak

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.ContactsContract
import android.provider.Settings
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

const val IZIN_KONTAK = Manifest.permission.READ_CONTACTS

enum class StatusIzin { BELUM_DIMINTA, PERLU_PENJELASAN, DITOLAK, DIIZINKAN }

fun Activity.cekStatusIzin(sudahDitolak: Boolean): StatusIzin {
    val hasil = ContextCompat.checkSelfPermission(this, IZIN_KONTAK)
    return when {
        hasil == PackageManager.PERMISSION_GRANTED -> StatusIzin.DIIZINKAN
        ActivityCompat.shouldShowRequestPermissionRationale(this, IZIN_KONTAK) ->
            StatusIzin.PERLU_PENJELASAN
        sudahDitolak -> StatusIzin.DITOLAK
        else -> StatusIzin.BELUM_DIMINTA
    }
}

fun Context.bukaPengaturanAplikasi() {
    val alamat = Uri.fromParts("package", packageName, null)
    startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, alamat))
}

suspend fun Context.hitungKontak(): Int = withContext(Dispatchers.IO) {
    contentResolver.query(
        ContactsContract.Contacts.CONTENT_URI,
        arrayOf(ContactsContract.Contacts._ID),
        null,
        null,
        null
    )?.use { hasil -> hasil.count } ?: 0
}
