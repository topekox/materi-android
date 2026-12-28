package id.belajarandroid.kabarrt;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.function.Consumer;

public class KoneksiViewModel extends ViewModel {

    public enum Keadaan { BELUM, MEMERIKSA, TERHUBUNG, GAGAL }

    private final MutableLiveData<Keadaan> keadaan = new MutableLiveData<>(Keadaan.BELUM);
    private final Consumer<Selesai> pemeriksa;

    public KoneksiViewModel() {
        this(KoneksiFirebase::periksa);
    }

    /** Dipakai test untuk mengganti Firebase dengan jawaban buatan. */
    KoneksiViewModel(Consumer<Selesai> pemeriksa) {
        this.pemeriksa = pemeriksa;
    }

    public LiveData<Keadaan> keadaan() {
        return keadaan;
    }

    public void periksa() {
        if (keadaan.getValue() == Keadaan.MEMERIKSA) {
            return;
        }
        keadaan.setValue(Keadaan.MEMERIKSA);
        pemeriksa.accept(kesalahan -> {
            if (kesalahan != null) {
                Log.w("KabarRT", "Firebase tidak bisa dihubungi", kesalahan);
            }
            keadaan.setValue(kesalahan == null ? Keadaan.TERHUBUNG : Keadaan.GAGAL);
        });
    }
}
