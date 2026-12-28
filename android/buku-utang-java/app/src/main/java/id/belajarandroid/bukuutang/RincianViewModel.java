package id.belajarandroid.bukuutang;

import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.SavedStateHandle;
import androidx.lifecycle.ViewModel;

import java.util.List;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class RincianViewModel extends ViewModel {

    /** Nama extra di Intent. Hilt memasukkan semua extra ke SavedStateHandle. */
    public static final String ID_ORANG = "idOrang";

    public enum Pesan { MELEBIHI_SISA, SUDAH_DIBAYAR, TERHAPUS }

    private final UtangRepository repository;
    private final long idOrang;
    private final LiveData<OrangSisa> orang;
    private final LiveData<List<Transaksi>> transaksi;
    private final MutableLiveData<Pesan> pesan = new MutableLiveData<>();
    private Transaksi terakhirDihapus;
    private Long tempoSebelumDihapus;

    @Inject
    public RincianViewModel(SavedStateHandle simpanan, UtangRepository repository) {
        this.repository = repository;
        Long id = simpanan.get(ID_ORANG);
        idOrang = id == null ? 0 : id;
        orang = repository.orang(idOrang);
        transaksi = repository.transaksi(idOrang);
    }

    public LiveData<OrangSisa> orang() {
        return orang;
    }

    public LiveData<List<Transaksi>> transaksi() {
        return transaksi;
    }

    /** Pesan yang belum ditampilkan, atau null. */
    public LiveData<Pesan> pesan() {
        return pesan;
    }

    public void pesanDitampilkan() {
        pesan.setValue(null);
    }

    public void utang(long jumlah, String keterangan) {
        catat(jumlah, keterangan);
    }

    public void bayar(long jumlah, String keterangan) {
        catat(-jumlah, keterangan);
    }

    private void catat(long jumlah, String keterangan) {
        Transaksi baru = new Transaksi(
                0, idOrang, jumlah, keterangan.trim(), System.currentTimeMillis());
        repository.catat(baru, berhasil -> {
            if (!berhasil) {
                pesan.postValue(Pesan.MELEBIHI_SISA);
            }
        });
    }

    public void batalkan(Transaksi dipilih) {
        OrangSisa sebelum = orang.getValue();
        Long tempo = sebelum == null ? null : sebelum.orang().jatuhTempo();
        repository.batalkan(dipilih, berhasil -> {
            if (berhasil) {
                terakhirDihapus = dipilih;
                tempoSebelumDihapus = tempo;
            }
            pesan.postValue(berhasil ? Pesan.TERHAPUS : Pesan.SUDAH_DIBAYAR);
        });
    }

    /**
     * Id dan waktunya sama seperti semula, jadi kembali ke urutan yang sama. Jatuh temponya ikut
     * dikembalikan, karena terhapus kalau sisa utangnya sempat menjadi 0.
     */
    public void urungkan() {
        repository.catat(terakhirDihapus, berhasil -> {
            if (!berhasil) {
                pesan.postValue(Pesan.MELEBIHI_SISA);
            } else if (tempoSebelumDihapus != null) {
                repository.aturJatuhTempo(idOrang, tempoSebelumDihapus);
            }
        });
    }

    public void aturJatuhTempo(@Nullable Long hari) {
        repository.aturJatuhTempo(idOrang, hari);
    }

    public void hapusOrang() {
        repository.hapusOrang(idOrang);
    }
}
