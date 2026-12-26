package id.belajarandroid.timer

import android.Manifest
import android.annotation.SuppressLint
import android.app.Notification
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

const val ID_BERJALAN = 1
const val ID_SELESAI = 2
private const val CHANNEL_BERJALAN = "berjalan"
private const val CHANNEL_SELESAI = "selesai"

fun Context.buatChannel() {
    val berjalan = NotificationChannelCompat
        .Builder(CHANNEL_BERJALAN, NotificationManagerCompat.IMPORTANCE_LOW)
        .setName(getString(R.string.channel_berjalan))
        .build()
    val selesai = NotificationChannelCompat
        .Builder(CHANNEL_SELESAI, NotificationManagerCompat.IMPORTANCE_HIGH)
        .setName(getString(R.string.channel_selesai))
        .build()
    NotificationManagerCompat.from(this)
        .createNotificationChannelsCompat(listOf(berjalan, selesai))
}

fun Context.notifikasiBerjalan(sisa: Int): Notification {
    val batal = PendingIntent.getBroadcast(
        this,
        0,
        Intent(this, BatalReceiver::class.java),
        PendingIntent.FLAG_IMMUTABLE
    )
    return NotificationCompat.Builder(this, CHANNEL_BERJALAN)
        .setSmallIcon(R.drawable.ic_teh)
        .setContentTitle(getString(R.string.judul_berjalan))
        .setContentText(getString(R.string.sisa_waktu, sisa))
        .setContentIntent(bukaAplikasi())
        .setOngoing(true)
        .setOnlyAlertOnce(true)
        .addAction(0, getString(R.string.batal), batal)
        .build()
}

fun Context.notifikasiSelesai(): Notification =
    NotificationCompat.Builder(this, CHANNEL_SELESAI)
        .setSmallIcon(R.drawable.ic_teh)
        .setContentTitle(getString(R.string.judul_selesai))
        .setContentText(getString(R.string.isi_selesai))
        .setContentIntent(bukaAplikasi())
        .setAutoCancel(true)
        .build()

private fun Context.bukaAplikasi(): PendingIntent {
    val intent = Intent(this, MainActivity::class.java)
        .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
    return PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE)
}

fun Context.bolehMemberiTahu(): Boolean =
    Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) ==
        PackageManager.PERMISSION_GRANTED

@SuppressLint("MissingPermission") // Izinnya diperiksa oleh bolehMemberiTahu().
fun Context.tampilkan(id: Int, notifikasi: Notification) {
    if (bolehMemberiTahu()) {
        NotificationManagerCompat.from(this).notify(id, notifikasi)
    }
}
