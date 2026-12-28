package id.belajarandroid.kabarrt;

import android.annotation.SuppressLint;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

import androidx.core.app.NotificationChannelCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

/** Channel dan tampilan notifikasi pengumuman. */
final class Pemberitahuan {

    private Pemberitahuan() {
    }

    static void buatChannel(Context context) {
        NotificationChannelCompat channel = new NotificationChannelCompat.Builder(
                context.getString(R.string.channel_pengumuman),
                NotificationManagerCompat.IMPORTANCE_HIGH)
                .setName(context.getString(R.string.pengumuman))
                .setDescription(context.getString(R.string.pengumuman_keterangan))
                .build();
        NotificationManagerCompat.from(context).createNotificationChannel(channel);
    }

    static boolean diizinkan(Context context) {
        return NotificationManagerCompat.from(context).areNotificationsEnabled();
    }

    @SuppressLint("MissingPermission") // Sudah diperiksa oleh diizinkan().
    static void tampilkan(Context context, int id, String judul, String isi) {
        if (!diizinkan(context)) {
            return;
        }
        PendingIntent bukaAplikasi = PendingIntent.getActivity(
                context,
                0,
                new Intent(context, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
                PendingIntent.FLAG_IMMUTABLE);
        NotificationCompat.Builder notifikasi = new NotificationCompat.Builder(
                context, context.getString(R.string.channel_pengumuman))
                .setSmallIcon(R.drawable.ic_lonceng)
                .setContentTitle(judul == null ? context.getString(R.string.app_name) : judul)
                .setContentText(isi)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(isi))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(bukaAplikasi)
                .setAutoCancel(true);
        NotificationManagerCompat.from(context).notify(id, notifikasi.build());
    }
}
