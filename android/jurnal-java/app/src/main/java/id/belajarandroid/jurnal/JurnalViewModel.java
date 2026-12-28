package id.belajarandroid.jurnal;

import android.app.Application;
import android.content.ContentResolver;
import android.net.Uri;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class JurnalViewModel extends AndroidViewModel {

    /** Satu thread untuk seluruh aplikasi, jadi membaca selalu menunggu tulisan sebelumnya. */
    private static final ExecutorService DISK = Executors.newSingleThreadExecutor();

    private final FileJurnal file;
    private final ContentResolver resolver;

    private final MutableLiveData<String> isi = new MutableLiveData<>();
    private final MutableLiveData<Integer> pesan = new MutableLiveData<>();

    public JurnalViewModel(@NonNull Application application) {
        super(application);
        file = new FileJurnal(application.getFilesDir());
        resolver = application.getContentResolver();
        kerjakan(R.string.gagal_membaca, () -> isi.postValue(file.baca()));
    }

    /** Null selama file-nya masih dibaca. */
    public LiveData<String> isi() {
        return isi;
    }

    public LiveData<Integer> pesan() {
        return pesan;
    }

    public void pesanSudahTampil() {
        pesan.setValue(null);
    }

    public void simpan(String teks) {
        if (teks.equals(isi.getValue())) {
            return;
        }
        isi.setValue(teks);
        kerjakan(R.string.gagal_menyimpan, () -> file.simpan(teks));
    }

    public void ekspor(Uri tujuan, String teks) {
        kerjakan(R.string.gagal_ekspor, () -> {
            try (OutputStream keluar = resolver.openOutputStream(tujuan, "wt")) {
                if (keluar == null) {
                    throw new FileNotFoundException(tujuan.toString());
                }
                keluar.write(teks.getBytes(StandardCharsets.UTF_8));
            }
            pesan.postValue(R.string.sudah_ekspor);
        });
    }

    public void impor(Uri asal) {
        kerjakan(R.string.gagal_impor, () -> {
            try (InputStream masuk = resolver.openInputStream(asal)) {
                if (masuk == null) {
                    throw new FileNotFoundException(asal.toString());
                }
                String teks = FileJurnal.bacaTeks(masuk);
                file.simpan(teks);
                isi.postValue(teks);
            }
            pesan.postValue(R.string.sudah_impor);
        });
    }

    private void kerjakan(int pesanGagal, Pekerjaan pekerjaan) {
        DISK.execute(() -> {
            try {
                pekerjaan.jalankan();
            } catch (IOException | SecurityException e) {
                Log.e("Jurnal", "Pekerjaan file gagal", e);
                pesan.postValue(pesanGagal);
            }
        });
    }

    private interface Pekerjaan {
        void jalankan() throws IOException;
    }
}
