package id.belajarandroid.bukuutang;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Mencatat permintaan, dan menjawab sesuai {@code diterima}. */
class UtangRepositoryPalsu implements UtangRepository {

    final List<String> catatan = new ArrayList<>();
    final List<Transaksi> tercatat = new ArrayList<>();
    boolean diterima = true;

    @Override
    public LiveData<List<OrangSisa>> cari(String kata) {
        catatan.add("cari '" + kata + "'");
        return new MutableLiveData<>(List.of());
    }

    @Override
    public LiveData<Long> total() {
        return new MutableLiveData<>(0L);
    }

    @Override
    public LiveData<OrangSisa> orang(long id) {
        return new MutableLiveData<>(new OrangSisa(new Orang(id, "Budi", 20_000L), 50_000));
    }

    @Override
    public LiveData<List<Transaksi>> transaksi(long orangId) {
        return new MutableLiveData<>(List.of());
    }

    @Override
    public void cariAtauBuat(String nama, Consumer<Long> id) {
        catatan.add("orang '" + nama + "'");
        id.accept(7L);
    }

    @Override
    public void catat(Transaksi transaksi, Consumer<Boolean> berhasil) {
        tercatat.add(transaksi);
        berhasil.accept(diterima);
    }

    @Override
    public void batalkan(Transaksi transaksi, Consumer<Boolean> berhasil) {
        berhasil.accept(diterima);
    }

    @Override
    public void aturJatuhTempo(long id, Long hari) {
        catatan.add("tempo " + id + " " + hari);
    }

    @Override
    public void hapusOrang(long id) {
        catatan.add("hapus " + id);
    }
}
