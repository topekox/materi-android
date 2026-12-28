package id.belajarandroid.bukuutang;

import android.content.Context;

import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.ExistingWorkPolicy;
import androidx.work.OneTimeWorkRequest;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import java.util.Calendar;
import java.util.TimeZone;
import java.util.concurrent.TimeUnit;

final class JadwalPengingat {

    static final int JAM = 9;

    private static final String HARIAN = "pengingat-harian";
    private static final String COBA = "pengingat-coba";

    private JadwalPengingat() {
    }

    /** Aman dipanggil setiap kali aplikasi dibuka: KEEP mempertahankan jadwal yang sudah ada. */
    static void pasang(Context context) {
        long jeda = jedaSampai(JAM, System.currentTimeMillis(), TimeZone.getDefault());
        PeriodicWorkRequest harian =
                new PeriodicWorkRequest.Builder(PengingatWorker.class, 1, TimeUnit.DAYS)
                        .setInitialDelay(jeda, TimeUnit.MILLISECONDS)
                        .build();
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                HARIAN, ExistingPeriodicWorkPolicy.KEEP, harian);
    }

    static void cobaSekarang(Context context) {
        WorkManager.getInstance(context).enqueueUniqueWork(COBA, ExistingWorkPolicy.REPLACE,
                OneTimeWorkRequest.from(PengingatWorker.class));
    }

    /** Milidetik sampai jam itu datang lagi. Kalau sekarang tepat jamnya, berarti besok. */
    static long jedaSampai(int jam, long sekarang, TimeZone zona) {
        Calendar tujuan = Calendar.getInstance(zona);
        tujuan.setTimeInMillis(sekarang);
        tujuan.set(Calendar.HOUR_OF_DAY, jam);
        tujuan.set(Calendar.MINUTE, 0);
        tujuan.set(Calendar.SECOND, 0);
        tujuan.set(Calendar.MILLISECOND, 0);
        if (tujuan.getTimeInMillis() <= sekarang) {
            tujuan.add(Calendar.DAY_OF_MONTH, 1);
        }
        return tujuan.getTimeInMillis() - sekarang;
    }
}
