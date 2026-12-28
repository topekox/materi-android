package id.belajarandroid.restoranjava;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.List;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class KeranjangViewModel extends ViewModel {

    static final int JUMLAH_MEJA = 20;

    private final RestoranRepository repository;
    private final LiveData<List<BarisMenu>> isi;
    private final LiveData<Pengiriman> pengiriman;
    private final MutableLiveData<Boolean> mengirim = new MutableLiveData<>(false);
    private final MutableLiveData<Pesan> masalah = new MutableLiveData<>();
    private final MutableLiveData<String> pesananBaru = new MutableLiveData<>();

    @Inject
    public KeranjangViewModel(RestoranRepository repository) {
        this.repository = repository;
        isi = repository.keranjang();
        pengiriman = repository.pengiriman();
    }

    public LiveData<List<BarisMenu>> isi() {
        return isi;
    }

    /** Berisi kalau keranjangnya terkunci. */
    public LiveData<Pengiriman> pengiriman() {
        return pengiriman;
    }

    public LiveData<Boolean> mengirim() {
        return mengirim;
    }

    public LiveData<Pesan> masalah() {
        return masalah;
    }

    /** Id pesanan yang baru diterima server. */
    public LiveData<String> pesananBaru() {
        return pesananBaru;
    }

    public void ubahJumlah(int menuId, int selisih) {
        repository.ubahJumlah(menuId, selisih);
    }

    public void ubahCatatan(int menuId, String catatan) {
        repository.ubahCatatan(menuId, catatan.trim());
    }

    /** Mejanya diabaikan kalau keranjangnya terkunci, karena memakai meja yang pertama. */
    public void pesan(int meja) {
        if (Boolean.TRUE.equals(mengirim.getValue())) {
            return;
        }
        mengirim.setValue(true);
        masalah.setValue(null);
        repository.pesan(meja, hasil -> {
            if (hasil instanceof Hasil.Berhasil<Pesanan> berhasil) {
                pesananBaru.postValue(berhasil.data().id());
            } else if (hasil != null) {
                masalah.postValue(hasil.masalah());
            }
            if (hasil instanceof Hasil.Ditolak<Pesanan>) {
                // Mungkin ada menu yang habis, jadi ambil keadaan terbarunya.
                repository.segarkanMenu(menu -> { });
            }
            mengirim.postValue(false);
        });
    }

    static boolean mejaSah(int meja) {
        return meja >= 1 && meja <= JUMLAH_MEJA;
    }
}
