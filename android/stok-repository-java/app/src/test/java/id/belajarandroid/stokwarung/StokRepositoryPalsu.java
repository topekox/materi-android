package id.belajarandroid.stokwarung;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.util.ArrayList;
import java.util.List;

/** Tidak menyimpan apa pun, hanya mencatat apa yang diminta ViewModel. */
class StokRepositoryPalsu implements StokRepository {

    final List<String> catatan = new ArrayList<>();
    private final MutableLiveData<Urutan> urutan = new MutableLiveData<>(Urutan.NAMA);

    @Override
    public LiveData<List<BarangLengkap>> cari(String kata, Urutan urutan) {
        catatan.add("cari '" + kata + "' " + urutan);
        return new MutableLiveData<>(List.of());
    }

    @Override
    public LiveData<List<KategoriJumlah>> kategori() {
        return new MutableLiveData<>(List.of());
    }

    @Override
    public LiveData<Long> nilaiStok() {
        return new MutableLiveData<>(0L);
    }

    @Override
    public LiveData<Urutan> urutan() {
        return urutan;
    }

    @Override
    public void gantiUrutan(Urutan baru) {
        urutan.setValue(baru);
    }

    @Override
    public void simpan(Barang barang, String kategori) {
        catatan.add("simpan " + barang.nama() + " di '" + kategori + "'");
    }

    @Override
    public void ubahStok(Barang barang, int selisih) {
        catatan.add("stok " + barang.nama() + " " + selisih);
    }

    @Override
    public void hapus(Barang barang) {
        catatan.add("hapus " + barang.nama());
    }

    @Override
    public void kembalikan(Barang barang) {
        catatan.add("kembalikan " + barang.nama());
    }

    @Override
    public void hapusKategori(long id) {
        catatan.add("hapus kategori " + id);
    }
}
