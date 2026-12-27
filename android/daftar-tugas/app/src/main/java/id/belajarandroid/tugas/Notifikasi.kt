package id.belajarandroid.tugas

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.net.toUri

private const val CHANNEL = "pengingat"

fun Context.buatChannel() {
    val channel = NotificationChannelCompat
        .Builder(CHANNEL, NotificationManagerCompat.IMPORTANCE_HIGH)
        .setName(getString(R.string.channel_pengingat))
        .build()
    NotificationManagerCompat.from(this).createNotificationChannel(channel)
}

fun Context.bolehNotifikasi(): Boolean =
    NotificationManagerCompat.from(this).areNotificationsEnabled()

@SuppressLint("MissingPermission") // Izinnya diperiksa oleh bolehNotifikasi().
fun Context.tampilkanPengingat(tugas: Tugas) {
    if (!bolehNotifikasi()) return

    val bukaTugas = Intent(Intent.ACTION_VIEW, alamat(tugas.id), this, MainActivity::class.java)
        .putExtra(EXTRA_ID, tugas.id)
        .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
    val titipanBuka = PendingIntent.getActivity(
        this,
        0,
        bukaTugas,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
    val notifikasi = NotificationCompat.Builder(this, CHANNEL)
        .setSmallIcon(R.drawable.ic_lonceng)
        .setContentTitle(tugas.judul)
        .setContentText(tugas.catatan.ifBlank { "Waktunya mengerjakan tugas ini" })
        .setCategory(NotificationCompat.CATEGORY_REMINDER)
        .setContentIntent(titipanBuka)
        .addAction(R.drawable.ic_lonceng, "Selesai", titipanSiaran(AKSI_SELESAI, tugas.id))
        .setAutoCancel(true)
        .build()
    NotificationManagerCompat.from(this).notify(tugas.id.toInt(), notifikasi)
}

fun Context.bukaPengaturanAplikasi() {
    val alamat = "package:$packageName".toUri()
    startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, alamat))
}
