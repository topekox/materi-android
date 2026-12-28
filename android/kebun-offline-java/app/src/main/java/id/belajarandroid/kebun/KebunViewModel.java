package id.belajarandroid.kebun;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.List;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class KebunViewModel extends ViewModel {

    private final KebunRepository repository;
    private final LiveData<List<Tanaman>> daftar;
    private final MutableLiveData<Boolean> memuat = new MutableLiveData<>(false);
    private final MutableLiveData<Pesan> galat = new MutableLiveData<>();

    @Inject
    public KebunViewModel(KebunRepository repository) {
        this.repository = repository;
        daftar = repository.daftar();
    }

    /** Selalu dari Room, jadi tetap terisi tanpa internet. */
    public LiveData<List<Tanaman>> daftar() {
        return daftar;
    }

    public LiveData<Boolean> memuat() {
        return memuat;
    }

    /** Null kalau penyegaran terakhir berhasil. */
    public LiveData<Pesan> galat() {
        return galat;
    }

    public long terakhirDiperbarui() {
        return repository.terakhirDiperbarui();
    }

    public void segarkan() {
        if (Boolean.TRUE.equals(memuat.getValue())) {
            return;
        }
        memuat.setValue(true);
        repository.segarkan(hasil -> {
            galat.postValue(hasil);
            memuat.postValue(false);
        });
    }
}
