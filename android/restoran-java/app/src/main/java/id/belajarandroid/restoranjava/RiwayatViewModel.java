package id.belajarandroid.restoranjava;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import java.util.List;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class RiwayatViewModel extends ViewModel {

    private final LiveData<List<Pesanan>> pesanan;

    @Inject
    public RiwayatViewModel(RestoranRepository repository) {
        pesanan = repository.semuaPesanan();
    }

    public LiveData<List<Pesanan>> pesanan() {
        return pesanan;
    }
}
