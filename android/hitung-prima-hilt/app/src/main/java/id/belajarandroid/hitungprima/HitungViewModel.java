package id.belajarandroid.hitungprima;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.SavedStateHandle;
import androidx.lifecycle.ViewModel;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;

@HiltViewModel
public class HitungViewModel extends ViewModel {

    private static final String KUNCI_BATAS = "batas";

    private final SavedStateHandle simpanan;
    private final Penghitung penghitung;
    private final ExecutorService executor;
    private final MutableLiveData<KeadaanHitung> keadaan =
            new MutableLiveData<>(KeadaanHitung.siap());

    private Future<?> pekerjaan;
    private int nomorPekerjaan = 0;

    @Inject
    public HitungViewModel(SavedStateHandle simpanan, Penghitung penghitung,
            ExecutorService executor) {
        this.simpanan = simpanan;
        this.penghitung = penghitung;
        this.executor = executor;
        Integer batasTerakhir = simpanan.get(KUNCI_BATAS);
        if (batasTerakhir != null) {
            mulai(batasTerakhir);
        }
    }

    /** Layar hanya bisa membaca. Yang mengubah isinya hanya ViewModel. */
    public LiveData<KeadaanHitung> keadaan() {
        return keadaan;
    }

    public void mulai(int batas) {
        simpanan.set(KUNCI_BATAS, batas);
        int nomor = gantiPekerjaan(KeadaanHitung.berjalan(0));
        pekerjaan = executor.submit(() -> kerjakan(nomor, batas));
    }

    public void batalkan() {
        simpanan.remove(KUNCI_BATAS);
        gantiPekerjaan(KeadaanHitung.dibatalkan());
        if (pekerjaan != null) {
            pekerjaan.cancel(true);
        }
    }

    /** Berjalan di thread milik executor. */
    private void kerjakan(int nomor, int batas) {
        long mulai = System.nanoTime();
        try {
            int jumlah = penghitung.hitung(batas, persen ->
                    kirim(nomor, KeadaanHitung.berjalan(persen)));
            long milidetik = (System.nanoTime() - mulai) / 1_000_000;
            kirim(nomor, KeadaanHitung.selesai(jumlah, milidetik));
        } catch (InterruptedException e) {
            // Dibatalkan. Keadaannya sudah diganti oleh batalkan().
        }
    }

    private synchronized int gantiPekerjaan(KeadaanHitung baru) {
        keadaan.postValue(baru);
        return ++nomorPekerjaan;
    }

    /** Kabar dari pekerjaan lama diabaikan. */
    private synchronized void kirim(int nomor, KeadaanHitung baru) {
        if (nomor == nomorPekerjaan) {
            keadaan.postValue(baru);
        }
    }

    /** Dipanggil saat layarnya benar-benar ditutup, bukan saat HP diputar. */
    @Override
    protected void onCleared() {
        // Executor dipakai bersama, jadi yang dihentikan hanya pekerjaan milik layar ini.
        if (pekerjaan != null) {
            pekerjaan.cancel(true);
        }
    }
}
