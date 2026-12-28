package id.belajarandroid.restoranjava;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.SavedStateHandle;
import androidx.lifecycle.ViewModel;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class PesananViewModel extends ViewModel {

    /** Nama extra di Intent. */
    public static final String ID_PESANAN = "idPesanan";

    private final RestoranRepository repository;
    private final String id;
    private final LiveData<Pesanan> pesanan;
    private final MutableLiveData<Pesan> masalah = new MutableLiveData<>();
    private volatile boolean bertanya;

    @Inject
    public PesananViewModel(SavedStateHandle simpanan, RestoranRepository repository) {
        this.repository = repository;
        String dikirim = simpanan.get(ID_PESANAN);
        id = dikirim == null ? "" : dikirim;
        pesanan = repository.pesanan(id);
    }

    public LiveData<Pesanan> pesanan() {
        return pesanan;
    }

    public LiveData<Pesan> masalah() {
        return masalah;
    }

    /** Dipanggil berkala. Dilewati kalau jawaban sebelumnya belum datang atau pesanannya selesai. */
    public void segarkan() {
        Pesanan sekarang = pesanan.getValue();
        if (bertanya || (sekarang != null && sekarang.status().selesai())) {
            return;
        }
        bertanya = true;
        repository.segarkanPesanan(id, hasil -> {
            masalah.postValue(hasil.masalah());
            bertanya = false;
        });
    }

    public void batalkan() {
        repository.batalkan(id, hasil -> masalah.postValue(hasil.masalah()));
    }
}
