package id.belajarandroid.bukuutang;

import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;

import java.util.List;
import java.util.function.Consumer;

/** Boleh dipanggil dari main thread. Jawaban untuk Consumer datang dari thread lain. */
public interface UtangRepository {

    LiveData<List<OrangSisa>> cari(String kata);

    LiveData<Long> total();

    LiveData<OrangSisa> orang(long id);

    LiveData<List<Transaksi>> transaksi(long orangId);

    /** Memberikan id orang yang sudah ada kalau namanya sama. */
    void cariAtauBuat(String nama, Consumer<Long> id);

    void catat(Transaksi transaksi, Consumer<Boolean> berhasil);

    void batalkan(Transaksi transaksi, Consumer<Boolean> berhasil);

    void aturJatuhTempo(long id, @Nullable Long hari);

    void hapusOrang(long id);
}
