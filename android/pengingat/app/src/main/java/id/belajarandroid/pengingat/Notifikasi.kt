package id.belajarandroid.pengingat

import android.Manifest
import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

private const val CHANNEL = "pengingat"
private const val ID_PENGINGAT = 1

fun Context.buatChannel() {
    val channel = NotificationChannelCompat
        .Builder(CHANNEL, NotificationManagerCompat.IMPORTANCE_HIGH)
        .setName(getString(R.string.channel_pengingat))
        .build()
    NotificationManagerCompat.from(this).createNotificationChannel(channel)
}

@SuppressLint("MissingPermission") // Izinnya diperiksa oleh bolehMemberiTahu().
fun Context.tampilkanPengingat(pesan: String) {
    if (!bolehMemberiTahu()) return
    buatChannel()

    val bukaAplikasi = Intent(this, MainActivity::class.java)
        .putExtra(EXTRA_PESAN, pesan)
        .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
    val titipan = PendingIntent.getActivity(
        this,
        0,
        bukaAplikasi,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
    val notifikasi = NotificationCompat.Builder(this, CHANNEL)
        .setSmallIcon(R.drawable.ic_lonceng)
        .setContentTitle(getString(R.string.judul_notifikasi))
        .setContentText(pesan)
        .setContentIntent(titipan)
        .setAutoCancel(true)
        .build()
    NotificationManagerCompat.from(this).notify(ID_PENGINGAT, notifikasi)
}

fun Context.bolehMemberiTahu(): Boolean =
    Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) ==
        PackageManager.PERMISSION_GRANTED

fun Context.bukaPengaturanAplikasi() {
    val alamat = Uri.fromParts("package", packageName, null)
    startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, alamat))
}
