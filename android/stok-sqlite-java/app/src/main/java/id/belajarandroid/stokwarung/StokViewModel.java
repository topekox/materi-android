package id.belajarandroid.stokwarung;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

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
    private final StokHelper helper;
    private final TabelBarang tabel;

    private final MutableLiveData<List<Barang>> daftar = new MutableLiveData<>();
    private final MutableLiveData<Long> nilaiStok = new MutableLiveData<>();

    /** Hanya dipakai di thread milik executor. */
    private String kata = "";

    public StokViewModel(@NonNull Application application) {
        super(application);
        helper = new StokHelper(application, "stok.db");
        tabel = new TabelBarang(helper);
        kerjakan(() -> { });
    }

    public LiveData<List<Barang>> daftar() {
        return daftar;
    }

    public LiveData<Long> nilaiStok() {
        return nilaiStok;
    }

    public void cari(String baru) {
        kerjakan(() -> kata = baru.trim());
    }

    public void simpan(Barang barang) {
        kerjakan(() -> {
            if (barang.id() == 0) {
                tabel.tambah(barang);
            } else {
                tabel.ubah(barang);
            }
        });
    }

    public void ubahStok(Barang barang, int selisih) {
        kerjakan(() -> tabel.ubahStok(barang, selisih));
    }

    public void hapus(Barang barang) {
        kerjakan(() -> tabel.hapus(barang));
    }

    public void kembalikan(Barang barang) {
        kerjakan(() -> tabel.tambah(barang));
    }

    public void isiContoh() {
        kerjakan(() -> tabel.tambahSemua(CONTOH));
    }

    /** SQLite tidak memberi tahu kalau datanya berubah, jadi daftarnya dibaca ulang sendiri. */
    private void kerjakan(Runnable pekerjaan) {
        executor.execute(() -> {
            pekerjaan.run();
            daftar.postValue(tabel.cari(kata));
            nilaiStok.postValue(tabel.nilaiStok());
        });
    }

    /** Pekerjaan yang sudah antre diselesaikan dulu, baru database-nya ditutup. */
    @Override
    protected void onCleared() {
        executor.execute(helper::close);
        executor.shutdown();
    }
}
