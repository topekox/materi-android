package id.belajarandroid.restoranjava;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import androidx.lifecycle.ViewModel;

import java.util.List;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class MenuViewModel extends ViewModel {

    private final RestoranRepository repository;
    private final MutableLiveData<String> dipilih = new MutableLiveData<>("");
    private final MutableLiveData<Boolean> memuat = new MutableLiveData<>(false);
    private final MutableLiveData<Pesan> masalah = new MutableLiveData<>();
    private final LiveData<List<BarisMenu>> menu;

    @Inject
    public MenuViewModel(RestoranRepository repository) {
        this.repository = repository;
        menu = Transformations.switchMap(dipilih, repository::menu);
        segarkan();
    }

    public LiveData<List<BarisMenu>> menu() {
        return menu;
    }

    public LiveData<List<String>> kategori() {
        return repository.kategori();
    }

    public LiveData<List<BarisMenu>> keranjang() {
        return repository.keranjang();
    }

    public LiveData<Pengiriman> pengiriman() {
        return repository.pengiriman();
    }

    public LiveData<Boolean> memuat() {
        return memuat;
    }

    /** Null kalau menunya berhasil diperbarui. */
    public LiveData<Pesan> masalah() {
        return masalah;
    }

    /** Kosong berarti semua. */
    public String dipilih() {
        return dipilih.getValue();
    }

    public void pilih(String kategori) {
        if (!kategori.equals(dipilih.getValue())) {
            dipilih.setValue(kategori);
        }
    }

    public void segarkan() {
        if (Boolean.TRUE.equals(memuat.getValue())) {
            return;
        }
        memuat.setValue(true);
        repository.segarkanMenu(hasil -> {
            masalah.postValue(hasil.masalah());
            memuat.postValue(false);
        });
    }

    public void ubahJumlah(int menuId, int selisih) {
        repository.ubahJumlah(menuId, selisih);
    }
}
