package id.belajarandroid.bukuutang;

import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.function.Consumer;

import javax.inject.Inject;

public class UtangRepositoryLokal implements UtangRepository {

    private final UtangDao dao;
    private final ExecutorService executor;

    @Inject
    public UtangRepositoryLokal(UtangDao dao, ExecutorService executor) {
        this.dao = dao;
        this.executor = executor;
    }

    @Override
    public LiveData<List<OrangSisa>> cari(String kata) {
        return dao.cari(kata);
    }

    @Override
    public LiveData<Long> total() {
        return dao.total();
    }

    @Override
    public LiveData<OrangSisa> orang(long id) {
        return dao.orang(id);
    }

    @Override
    public LiveData<List<Transaksi>> transaksi(long orangId) {
        return dao.transaksi(orangId);
    }

    @Override
    public void cariAtauBuat(String nama, Consumer<Long> id) {
        executor.execute(() -> id.accept(dao.cariAtauBuat(nama)));
    }

    @Override
    public void catat(Transaksi transaksi, Consumer<Boolean> berhasil) {
        executor.execute(() -> berhasil.accept(dao.catat(transaksi)));
    }

    @Override
    public void batalkan(Transaksi transaksi, Consumer<Boolean> berhasil) {
        executor.execute(() -> berhasil.accept(dao.batalkan(transaksi)));
    }

    @Override
    public void aturJatuhTempo(long id, @Nullable Long hari) {
        executor.execute(() -> dao.aturJatuhTempo(id, hari));
    }

    @Override
    public void hapusOrang(long id) {
        executor.execute(() -> dao.hapusOrang(id));
    }
}
