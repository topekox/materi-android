package id.belajarandroid.timerjava;

import android.Manifest;
import android.app.Notification;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationChannelCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

public final class Notifikasi {

    public static final int ID_BERJALAN = 1;
    public static final int ID_SELESAI = 2;

    private static final String CHANNEL_BERJALAN = "berjalan";
    private static final String CHANNEL_SELESAI = "selesai";

    private Notifikasi() {
    }

    public static void buatChannel(Context context) {
        NotificationManagerCompat pengelola = NotificationManagerCompat.from(context);
        pengelola.createNotificationChannel(new NotificationChannelCompat
                .Builder(CHANNEL_BERJALAN, NotificationManagerCompat.IMPORTANCE_LOW)
                .setName(context.getString(R.string.channel_berjalan))
                .build());
        pengelola.createNotificationChannel(new NotificationChannelCompat
                .Builder(CHANNEL_SELESAI, NotificationManagerCompat.IMPORTANCE_HIGH)
                .setName(context.getString(R.string.channel_selesai))
                .build());
    }

    public static Notification berjalan(Context context, int sisa) {
        PendingIntent batal = PendingIntent.getBroadcast(
                context, 0, new Intent(context, BatalReceiver.class), PendingIntent.FLAG_IMMUTABLE);

        return new NotificationCompat.Builder(context, CHANNEL_BERJALAN)
                .setSmallIcon(R.drawable.ic_teh)
                .setContentTitle(context.getString(R.string.judul_berjalan))
                .setContentText(context.getString(R.string.sisa, sisa))
                .setContentIntent(bukaAplikasi(context))
                .addAction(0, context.getString(R.string.batal), batal)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .build();
    }

    public static Notification selesai(Context context) {
        return new NotificationCompat.Builder(context, CHANNEL_SELESAI)
                .setSmallIcon(R.drawable.ic_teh)
                .setContentTitle(context.getString(R.string.judul_selesai))
                .setContentText(context.getString(R.string.isi_selesai))
                .setContentIntent(bukaAplikasi(context))
                .setAutoCancel(true)
                .build();
    }

    public static void tampilkan(Context context, int id, Notification notifikasi) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        NotificationManagerCompat.from(context).notify(id, notifikasi);
    }

    private static PendingIntent bukaAplikasi(Context context) {
        Intent intent = new Intent(context, MainActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        return PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_IMMUTABLE);
    }
}
