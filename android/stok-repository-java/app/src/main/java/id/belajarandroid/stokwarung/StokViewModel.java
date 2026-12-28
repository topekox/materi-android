package id.belajarandroid.stokwarung;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.Transformations;
import androidx.lifecycle.ViewModel;

import java.util.List;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class StokViewModel extends ViewModel {

    /** Dua hal yang menentukan isi daftar. */
    private record Permintaan(String kata, Urutan urutan) {
    }

    private final StokRepository repository;
    private final MediatorLiveData<Permintaan> permintaan = new MediatorLiveData<>();
    private final LiveData<List<BarangLengkap>> daftar;
    private String kata = "";

    @Inject
    public StokViewModel(StokRepository repository) {
        this.repository = repository;
        permintaan.addSource(repository.urutan(), urutan ->
                permintaan.setValue(new Permintaan(kata, urutan)));
        daftar = Transformations.switchMap(permintaan, p ->
                repository.cari(p.kata(), p.urutan()));
    }

    public LiveData<List<BarangLengkap>> daftar() {
        return daftar;
    }

    public LiveData<List<KategoriJumlah>> kategori() {
        return repository.kategori();
    }

    public LiveData<Long> nilaiStok() {
        return repository.nilaiStok();
    }

    public LiveData<Urutan> urutan() {
        return repository.urutan();
    }

    public void gantiUrutan(Urutan urutan) {
        repository.gantiUrutan(urutan);
    }

    public void cari(String baru) {
        kata = baru.trim();
        permintaan.setValue(new Permintaan(kata, repository.urutan().getValue()));
    }

    public void simpan(Barang barang, String kategori) {
        repository.simpan(barang, kategori);
    }

    public void ubahStok(Barang barang, int selisih) {
        repository.ubahStok(barang, selisih);
    }

    public void hapus(Barang barang) {
        repository.hapus(barang);
    }

    public void kembalikan(Barang barang) {
        repository.kembalikan(barang);
    }

    public void hapusKategori(long id) {
        repository.hapusKategori(id);
    }

    public void isiContoh() {
        simpan(new Barang(0, "Beras 5 kg", 75_000, 8, null), "Bahan pokok");
        simpan(new Barang(0, "Gula 1 kg", 17_500, 12, null), "Bahan pokok");
        simpan(new Barang(0, "Kopi bubuk", 12_000, 20, null), "Minuman");
        simpan(new Barang(0, "Sabun mandi", 4_500, 3, null), "");
    }
}
