package id.belajarandroid.ceksitus;

import android.content.Context;

import androidx.lifecycle.LiveData;
import androidx.work.BackoffPolicy;
import androidx.work.Constraints;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.ExistingWorkPolicy;
import androidx.work.NetworkType;
import androidx.work.OneTimeWorkRequest;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkInfo;
import androidx.work.WorkManager;

import java.util.List;
import java.util.concurrent.TimeUnit;

/** Satu-satunya tempat yang berbicara dengan WorkManager. */
public class JadwalCek {

    private static final String SEKALI = "cek-sekali";
    private static final String BERKALA = "cek-berkala";

    private static final Constraints BUTUH_INTERNET = new Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build();

    private final WorkManager workManager;

    public JadwalCek(Context context) {
        workManager = WorkManager.getInstance(context);
    }

    public void cekSekarang() {
        OneTimeWorkRequest permintaan = new OneTimeWorkRequest.Builder(CekSitusWorker.class)
                .setConstraints(BUTUH_INTERNET)
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 10, TimeUnit.SECONDS)
                .build();
        workManager.enqueueUniqueWork(SEKALI, ExistingWorkPolicy.KEEP, permintaan);
    }

    public void batalkanCekSekarang() {
        workManager.cancelUniqueWork(SEKALI);
    }

    public void nyalakanBerkala() {
        PeriodicWorkRequest permintaan =
                new PeriodicWorkRequest.Builder(CekSitusWorker.class, 15, TimeUnit.MINUTES)
                        .setConstraints(BUTUH_INTERNET)
                        .build();
        workManager.enqueueUniquePeriodicWork(
                BERKALA, ExistingPeriodicWorkPolicy.UPDATE, permintaan);
    }

    public void matikanBerkala() {
        workManager.cancelUniqueWork(BERKALA);
    }

    public LiveData<List<WorkInfo>> keadaanSekali() {
        return workManager.getWorkInfosForUniqueWorkLiveData(SEKALI);
    }

    public LiveData<List<WorkInfo>> keadaanBerkala() {
        return workManager.getWorkInfosForUniqueWorkLiveData(BERKALA);
    }
}
