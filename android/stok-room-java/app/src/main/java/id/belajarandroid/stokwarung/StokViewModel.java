package id.belajarandroid.stokwarung;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class StokViewModel extends AndroidViewModel {

    private static final List<Barang> CONTOH = List.of(
            new Barang(0, "Beras 5 kg", 75_000, 8),
            new Barang(0, "Gula 1 kg", 17_500, 12),
            new Barang(0, "Kopi bubuk", 12_000, 20),
            new Barang(0, "Sabun mandi", 4_500, 3));

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final BarangDao dao;

    private final MutableLiveData<String> kata = new MutableLiveData<>("");
    private final LiveData<List<Barang>> daftar;

    public StokViewModel(@NonNull Application application) {
        super(application);
        dao = StokDatabase.ambil(application).barangDao();
        daftar = Transformations.switchMap(kata, dao::cari);
    }

    public LiveData<List<Barang>> daftar() {
        return daftar;
    }

    public LiveData<Long> nilaiStok() {
        return dao.nilaiStok();
    }

    public void cari(String baru) {
        kata.setValue(baru.trim());
    }

    public void simpan(Barang barang) {
        executor.execute(() -> {
            if (barang.id() == 0) {
                dao.tambah(barang);
            } else {
                dao.ubah(barang);
            }
        });
    }

    public void ubahStok(Barang barang, int selisih) {
        executor.execute(() -> dao.ubahStok(barang.id(), selisih));
    }

    public void hapus(Barang barang) {
        executor.execute(() -> dao.hapus(barang));
    }

    public void kembalikan(Barang barang) {
        executor.execute(() -> dao.tambah(barang));
    }

    public void isiContoh() {
        executor.execute(() -> dao.tambahSemua(CONTOH));
    }

    /** Pekerjaan yang sudah antre tetap diselesaikan. */
    @Override
    protected void onCleared() {
        executor.shutdown();
    }
}
