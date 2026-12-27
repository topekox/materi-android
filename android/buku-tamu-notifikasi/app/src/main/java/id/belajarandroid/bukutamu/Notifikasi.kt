package id.belajarandroid.bukutamu

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

/** Harus sama dengan nilai default_notification_channel_id di manifest. */
private const val CHANNEL_PENGUMUMAN = "pengumuman"

fun Context.buatChannel() {
    val channel = NotificationChannelCompat.Builder(
        CHANNEL_PENGUMUMAN,
        NotificationManagerCompat.IMPORTANCE_HIGH
    )
        .setName("Pengumuman")
        .setDescription("Kabar dari pengelola Buku Tamu")
        .build()
    NotificationManagerCompat.from(this).createNotificationChannel(channel)
}

fun Context.bolehNotifikasi(): Boolean =
    NotificationManagerCompat.from(this).areNotificationsEnabled()

@SuppressLint("MissingPermission") // Sudah diperiksa oleh bolehNotifikasi().
fun Context.tampilkanPengumuman(id: Int, judul: String?, isi: String?) {
    if (!bolehNotifikasi()) return

    val bukaAplikasi = PendingIntent.getActivity(
        this,
        0,
        Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
        PendingIntent.FLAG_IMMUTABLE
    )
    val notifikasi = NotificationCompat.Builder(this, CHANNEL_PENGUMUMAN)
        .setSmallIcon(R.drawable.ic_lonceng)
        .setContentTitle(judul ?: getString(R.string.app_name))
        .setContentText(isi)
        .setStyle(NotificationCompat.BigTextStyle().bigText(isi))
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setContentIntent(bukaAplikasi)
        .setAutoCancel(true)
        .build()
    NotificationManagerCompat.from(this).notify(id, notifikasi)
}
