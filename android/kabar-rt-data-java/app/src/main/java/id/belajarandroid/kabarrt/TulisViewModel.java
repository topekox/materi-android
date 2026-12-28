package id.belajarandroid.kabarrt;

import android.util.Log;

import androidx.annotation.StringRes;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.concurrent.TimeoutException;

public class TulisViewModel extends ViewModel {

    private final AkunRepository akun;
    private final KabarRepository repository;
    private final LiveData<Boolean> tersambung;
    private final MutableLiveData<Boolean> sibuk = new MutableLiveData<>(false);
    private final MutableLiveData<Integer> pesan = new MutableLiveData<>();
    private final MutableLiveData<Boolean> terkirim = new MutableLiveData<>(false);
    /** Dibuat sekali, jadi mengirim ulang menimpa kabar yang sama, bukan menambah yang baru. */
    private final String id;

    public TulisViewModel() {
        this(Layanan.akun(), Layanan.kabar());
    }

    TulisViewModel(AkunRepository akun, KabarRepository repository) {
        this.akun = akun;
        this.repository = repository;
        tersambung = repository.tersambung();
        id = repository.idBaru();
    }

    public LiveData<Boolean> tersambung() {
        return tersambung;
    }

    public LiveData<Boolean> sibuk() {
        return sibuk;
    }

    /** Nomor string yang ditampilkan, atau null kalau tidak ada. */
    public LiveData<Integer> pesan() {
        return pesan;
    }

    public LiveData<Boolean> terkirim() {
        return terkirim;
    }

    public void kirim(String judul, String isi) {
        Pengguna penulis = akun.pengguna().getValue();
        if (penulis == null || Boolean.TRUE.equals(sibuk.getValue())) {
            return;
        }
        if (judul.isEmpty() || isi.isEmpty()) {
            pesan.setValue(R.string.isi_dulu);
            return;
        }
        sibuk.setValue(true);
        pesan.setValue(null);
        repository.simpan(id, penulis, judul, isi, this::selesai);
    }

    private void selesai(Exception kesalahan) {
        sibuk.setValue(false);
        if (kesalahan == null) {
            terkirim.setValue(true);
            return;
        }
        Log.w("KabarRT", "Kabar gagal dikirim", kesalahan);
        pesan.setValue(pesanUntuk(kesalahan));
    }

    @StringRes
    private static int pesanUntuk(Exception kesalahan) {
        return kesalahan instanceof TimeoutException ? R.string.belum_dijawab : R.string.ditolak;
    }
}
