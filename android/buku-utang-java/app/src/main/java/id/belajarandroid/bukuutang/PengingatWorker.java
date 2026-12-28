package id.belajarandroid.bukuutang;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import java.util.List;

import dagger.hilt.EntryPoint;
import dagger.hilt.InstallIn;
import dagger.hilt.android.EntryPointAccessors;
import dagger.hilt.components.SingletonComponent;

/** Berjalan di thread latar belakang, jadi boleh langsung membaca database. */
public class PengingatWorker extends Worker {

    /** Worker dibuat oleh WorkManager, bukan Hilt, jadi DAO-nya diambil lewat pintu ini. */
    @EntryPoint
    @InstallIn(SingletonComponent.class)
    interface Pintu {
        UtangDao dao();
    }

    public PengingatWorker(@NonNull Context context, @NonNull WorkerParameters parameter) {
        super(context, parameter);
    }

    @NonNull
    @Override
    public Result doWork() {
        Context context = getApplicationContext();
        UtangDao dao = EntryPointAccessors.fromApplication(context, Pintu.class).dao();
        List<OrangSisa> daftar = dao.jatuhTempo(Tanggal.hariIni());
        if (daftar.isEmpty()) {
            Notifikasi.hapus(context);
        } else {
            Notifikasi.tampilkan(context, daftar);
        }
        return Result.success();
    }
}
