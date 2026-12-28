package id.belajarandroid.ceksitus;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;

public class CekSitusWorker extends Worker {

    private static final String ALAMAT = "https://topekox.my.id/materi-android/";
    private static final int BATAS_PERCOBAAN = 3;
    private static final int BATAS_TUNGGU_MS = 10_000;

    public CekSitusWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    /** Berjalan di thread latar belakang milik WorkManager. */
    @NonNull
    @Override
    public Result doWork() {
        CatatanCek catatan = new CatatanCek(getApplicationContext());
        int percobaan = getRunAttemptCount() + 1;
        Log.d("CekSitus", "Percobaan ke-" + percobaan);
        try {
            catatan.simpan(ambilKode(), System.currentTimeMillis());
            return Result.success();
        } catch (IOException e) {
            Log.w("CekSitus", "Gagal menghubungi situs", e);
            if (percobaan < BATAS_PERCOBAAN) {
                return Result.retry();
            }
            catatan.simpan(CatatanCek.TIDAK_TERHUBUNG, System.currentTimeMillis());
            return Result.failure();
        }
    }

    private int ambilKode() throws IOException {
        HttpURLConnection koneksi = (HttpURLConnection) new URL(ALAMAT).openConnection();
        try {
            koneksi.setRequestMethod("HEAD");
            koneksi.setConnectTimeout(BATAS_TUNGGU_MS);
            koneksi.setReadTimeout(BATAS_TUNGGU_MS);
            return koneksi.getResponseCode();
        } finally {
            koneksi.disconnect();
        }
    }
}
