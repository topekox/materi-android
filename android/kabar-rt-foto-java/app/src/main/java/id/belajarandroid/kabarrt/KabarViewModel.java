package id.belajarandroid.kabarrt;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import androidx.lifecycle.ViewModel;

public class KabarViewModel extends ViewModel {

    private final AkunRepository akun;
    private final KabarRepository repository;
    private final FotoRepository foto;
    private final MutableLiveData<Integer> percobaan = new MutableLiveData<>(0);
    private final MutableLiveData<Integer> info = new MutableLiveData<>();
    private final LiveData<KeadaanKabar> keadaan;
    private final LiveData<Boolean> tersambung;

    public KabarViewModel() {
        this(Layanan.akun(), Layanan.kabar(), Layanan.foto());
    }

    KabarViewModel(AkunRepository akun, KabarRepository repository, FotoRepository foto) {
        this.akun = akun;
        this.repository = repository;
        this.foto = foto;
        keadaan = Transformations.switchMap(percobaan, nomor -> repository.kabar());
        tersambung = repository.tersambung();
    }

    public LiveData<Pengguna> pengguna() {
        return akun.pengguna();
    }

    public LiveData<KeadaanKabar> keadaan() {
        return keadaan;
    }

    public LiveData<Boolean> tersambung() {
        return tersambung;
    }

    /** Nomor string untuk Snackbar, atau null kalau tidak ada. */
    public LiveData<Integer> info() {
        return info;
    }

    public void infoSudahTampil() {
        info.setValue(null);
    }

    /** Setelah ditolak server, listener-nya mati. Jadi harus dibuat yang baru. */
    public void cobaLagi() {
        percobaan.setValue(percobaan.getValue() + 1);
    }

    /** Fotonya dihapus lebih dulu. Kalau gagal, kabarnya masih ada dan bisa dicoba lagi. */
    public void hapus(Kabar kabar) {
        if (!kabar.foto()) {
            repository.hapus(kabar, this::selesaiHapus);
            return;
        }
        foto.hapus(kabar.uid(), kabar.id(), kesalahan -> {
            if (kesalahan == null) {
                repository.hapus(kabar, this::selesaiHapus);
            } else {
                selesaiHapus(kesalahan);
            }
        });
    }

    private void selesaiHapus(Exception kesalahan) {
        if (kesalahan != null) {
            Log.w("KabarRT", "Kabar gagal dihapus", kesalahan);
            info.setValue(R.string.gagal_hapus);
        }
    }

    public void keluar() {
        akun.keluar();
    }
}
