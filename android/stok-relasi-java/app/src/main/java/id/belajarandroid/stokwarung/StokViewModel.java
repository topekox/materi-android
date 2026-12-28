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

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final BarangDao dao;

    private final MutableLiveData<String> kata = new MutableLiveData<>("");
    private final LiveData<List<BarangLengkap>> daftar;

    public StokViewModel(@NonNull Application application) {
        super(application);
        dao = StokDatabase.ambil(application).barangDao();
        daftar = Transformations.switchMap(kata, dao::cari);
    }

    public LiveData<List<BarangLengkap>> daftar() {
        return daftar;
    }

    public LiveData<List<KategoriJumlah>> kategori() {
        return dao.kategori();
    }

    public LiveData<Long> nilaiStok() {
        return dao.nilaiStok();
    }

    public void cari(String baru) {
        kata.setValue(baru.trim());
    }

    public void simpan(Barang barang, String kategori) {
        executor.execute(() -> dao.simpan(barang, kategori));
    }

    public void ubahStok(Barang barang, int selisih) {
        executor.execute(() -> dao.ubahStok(barang.id(), selisih));
    }

    public void hapus(Barang barang) {
        executor.execute(() -> dao.hapus(barang));
    }

    public void kembalikan(Barang barang) {
        executor.execute(() -> dao.kembalikan(barang));
    }

    public void hapusKategori(long id) {
        executor.execute(() -> dao.hapusKategori(id));
    }

    public void isiContoh() {
        simpan(new Barang(0, "Beras 5 kg", 75_000, 8, null), "Bahan pokok");
        simpan(new Barang(0, "Gula 1 kg", 17_500, 12, null), "Bahan pokok");
        simpan(new Barang(0, "Kopi bubuk", 12_000, 20, null), "Minuman");
        simpan(new Barang(0, "Sabun mandi", 4_500, 3, null), "");
    }

    /** Pekerjaan yang sudah antre tetap diselesaikan. */
    @Override
    protected void onCleared() {
        executor.shutdown();
    }
}
