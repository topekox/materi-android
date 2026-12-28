package id.belajarandroid.bukuutang;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import androidx.lifecycle.ViewModel;

import java.util.List;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class DaftarViewModel extends ViewModel {

    private final UtangRepository repository;
    private final MutableLiveData<String> kata = new MutableLiveData<>("");
    private final MutableLiveData<Long> dibuka = new MutableLiveData<>();
    private final LiveData<List<OrangSisa>> daftar;

    @Inject
    public DaftarViewModel(UtangRepository repository) {
        this.repository = repository;
        daftar = Transformations.switchMap(kata, repository::cari);
    }

    public LiveData<List<OrangSisa>> daftar() {
        return daftar;
    }

    public LiveData<Long> total() {
        return repository.total();
    }

    /** Id orang yang harus dibuka, atau null kalau tidak ada. */
    public LiveData<Long> dibuka() {
        return dibuka;
    }

    public void sudahDibuka() {
        dibuka.setValue(null);
    }

    public boolean sedangMencari() {
        return !kata.getValue().isEmpty();
    }

    public void cari(String baru) {
        String rapi = baru.trim();
        if (!rapi.equals(kata.getValue())) {
            kata.setValue(rapi);
        }
    }

    public void tambahOrang(String nama) {
        String rapi = nama.trim();
        if (!rapi.isEmpty()) {
            repository.cariAtauBuat(rapi, dibuka::postValue);
        }
    }
}
