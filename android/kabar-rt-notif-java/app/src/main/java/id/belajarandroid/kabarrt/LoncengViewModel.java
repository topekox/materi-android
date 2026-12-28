package id.belajarandroid.kabarrt;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

/** Lonceng menyala kalau pengguna memilihnya dan notifikasinya diizinkan. */
public class LoncengViewModel extends ViewModel {

    private final PengumumanRepository repository;
    private final MutableLiveData<Boolean> menyala = new MutableLiveData<>(false);
    private boolean diizinkan;

    public LoncengViewModel() {
        this(Layanan.pengumuman());
    }

    LoncengViewModel(PengumumanRepository repository) {
        this.repository = repository;
    }

    public LiveData<Boolean> menyala() {
        return menyala;
    }

    /** Dipanggil setiap kali layar tampil, karena izinnya bisa diubah di Pengaturan. */
    public void perbaruiIzin(boolean diizinkan) {
        this.diizinkan = diizinkan;
        menyala.setValue(diizinkan && repository.dipilih());
    }

    public void ubah(boolean nyala) {
        repository.ubah(nyala);
        menyala.setValue(diizinkan && nyala);
    }
}
