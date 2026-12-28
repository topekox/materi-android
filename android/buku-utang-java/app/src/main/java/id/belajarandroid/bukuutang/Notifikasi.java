package id.belajarandroid.bukuutang;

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
import androidx.core.app.TaskStackBuilder;
import androidx.core.content.ContextCompat;

import java.util.List;

final class Notifikasi {

    private static final int ID = 1;
    private static final String CHANNEL = "jatuh-tempo";

    private Notifikasi() {
    }

    static void buatChannel(Context context) {
        NotificationManagerCompat.from(context).createNotificationChannel(
                new NotificationChannelCompat
                        .Builder(CHANNEL, NotificationManagerCompat.IMPORTANCE_DEFAULT)
                        .setName(context.getString(R.string.channel))
                        .build());
    }

    static void tampilkan(Context context, List<OrangSisa> daftar) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        NotificationManagerCompat.from(context).notify(ID, buat(context, daftar));
    }

    static void hapus(Context context) {
        NotificationManagerCompat.from(context).cancel(ID);
    }

    private static Notification buat(Context context, List<OrangSisa> daftar) {
        String judul = context.getString(R.string.notifikasi_judul, daftar.size());
        NotificationCompat.InboxStyle rincian = new NotificationCompat.InboxStyle();
        for (OrangSisa baris : daftar) {
            rincian.addLine(tulis(context, baris));
        }
        // Yang tampil di layar kunci kalau pengguna menyembunyikan isi notifikasi.
        Notification tanpaNama = new NotificationCompat.Builder(context, CHANNEL)
                .setSmallIcon(R.drawable.ic_buku)
                .setContentTitle(judul)
                .build();
        return new NotificationCompat.Builder(context, CHANNEL)
                .setSmallIcon(R.drawable.ic_buku)
                .setContentTitle(judul)
                .setContentText(tulis(context, daftar.get(0)))
                .setStyle(rincian)
                .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
                .setPublicVersion(tanpaNama)
                .setContentIntent(tujuan(context, daftar))
                .setAutoCancel(true)
                .build();
    }

    private static String tulis(Context context, OrangSisa baris) {
        return context.getString(R.string.notifikasi_baris,
                baris.orang().nama(), Rupiah.tulis(baris.sisa()));
    }

    /** Satu orang membuka rinciannya, dan lebih dari satu membuka daftarnya. */
    private static PendingIntent tujuan(Context context, List<OrangSisa> daftar) {
        TaskStackBuilder tumpukan = TaskStackBuilder.create(context)
                .addNextIntent(new Intent(context, MainActivity.class));
        if (daftar.size() == 1) {
            tumpukan.addNextIntent(new Intent(context, RincianActivity.class)
                    .putExtra(RincianViewModel.ID_ORANG, daftar.get(0).orang().id()));
        }
        return tumpukan.getPendingIntent(
                0, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }
}
