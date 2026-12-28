package id.belajarandroid.stokwarung;

import android.content.SharedPreferences;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.util.List;
import java.util.concurrent.ExecutorService;

import javax.inject.Inject;
import javax.inject.Singleton;

/** Barang disimpan di Room, dan pilihan urutan di SharedPreferences. */
@Singleton
public class StokRepositoryLokal implements StokRepository {

    private static final String KUNCI_URUTAN = "urutan";

    private final BarangDao dao;
    private final SharedPreferences pengaturan;
    private final ExecutorService executor;
    private final MutableLiveData<Urutan> urutan;

    @Inject
    public StokRepositoryLokal(BarangDao dao, SharedPreferences pengaturan,
            ExecutorService executor) {
        this.dao = dao;
        this.pengaturan = pengaturan;
        this.executor = executor;
        urutan = new MutableLiveData<>(bacaUrutan());
    }

    @Override
    public LiveData<List<BarangLengkap>> cari(String kata, Urutan urutan) {
        return dao.cari(kata, urutan == Urutan.STOK);
    }

    @Override
    public LiveData<List<KategoriJumlah>> kategori() {
        return dao.kategori();
    }

    @Override
    public LiveData<Long> nilaiStok() {
        return dao.nilaiStok();
    }

    @Override
    public LiveData<Urutan> urutan() {
        return urutan;
    }

    @Override
    public void gantiUrutan(Urutan baru) {
        pengaturan.edit().putString(KUNCI_URUTAN, baru.name()).apply();
        urutan.setValue(baru);
    }

    @Override
    public void simpan(Barang barang, String kategori) {
        executor.execute(() -> dao.simpan(barang, kategori));
    }

    @Override
    public void ubahStok(Barang barang, int selisih) {
        executor.execute(() -> dao.ubahStok(barang.id(), selisih));
    }

    @Override
    public void hapus(Barang barang) {
        executor.execute(() -> dao.hapus(barang));
    }

    @Override
    public void kembalikan(Barang barang) {
        executor.execute(() -> dao.kembalikan(barang));
    }

    @Override
    public void hapusKategori(long id) {
        executor.execute(() -> dao.hapusKategori(id));
    }

    private Urutan bacaUrutan() {
        String nama = pengaturan.getString(KUNCI_URUTAN, Urutan.NAMA.name());
        return Urutan.STOK.name().equals(nama) ? Urutan.STOK : Urutan.NAMA;
    }
}
