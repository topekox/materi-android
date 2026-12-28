package id.belajarandroid.timerjava;

import android.app.Service;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.SystemClock;

import androidx.core.app.NotificationManagerCompat;
import androidx.core.app.ServiceCompat;

public class TimerService extends Service {

    private static final long DURASI = 30_000;

    /** Waktu selesai menurut jam sejak HP menyala. 0 berarti timer tidak berjalan. */
    private static long selesaiPada = 0;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable detak = this::perbarui;

    public static int sisaDetik() {
        long sisa = selesaiPada - SystemClock.elapsedRealtime();
        return selesaiPada == 0 || sisa <= 0 ? 0 : (int) ((sisa + 999) / 1000);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        selesaiPada = SystemClock.elapsedRealtime() + DURASI;
        NotificationManagerCompat.from(this).cancel(Notifikasi.ID_SELESAI);
        ServiceCompat.startForeground(
                this,
                Notifikasi.ID_BERJALAN,
                Notifikasi.berjalan(this, sisaDetik()),
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SHORT_SERVICE);

        handler.removeCallbacks(detak);
        handler.postDelayed(detak, 1000);
        return START_NOT_STICKY;
    }

    private void perbarui() {
        int sisa = sisaDetik();
        if (sisa == 0) {
            Notifikasi.tampilkan(this, Notifikasi.ID_SELESAI, Notifikasi.selesai(this));
            stopSelf();
            return;
        }
        Notifikasi.tampilkan(this, Notifikasi.ID_BERJALAN, Notifikasi.berjalan(this, sisa));
        handler.postDelayed(detak, 1000);
    }

    /** Dipanggil saat batas waktu shortService habis. Kalau diabaikan, aplikasi dianggap macet. */
    @Override
    public void onTimeout(int startId) {
        stopSelf();
    }

    @Override
    public void onDestroy() {
        handler.removeCallbacks(detak);
        selesaiPada = 0;
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
