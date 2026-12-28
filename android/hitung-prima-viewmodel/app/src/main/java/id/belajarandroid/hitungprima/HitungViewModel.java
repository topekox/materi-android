package id.belajarandroid.hitungprima;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.SavedStateHandle;
import androidx.lifecycle.ViewModel;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class HitungViewModel extends ViewModel {

    private static final String KUNCI_BATAS = "batas";

    private final SavedStateHandle simpanan;
    private final ExecutorService executor;
    private final MutableLiveData<KeadaanHitung> keadaan =
            new MutableLiveData<>(KeadaanHitung.siap());

    private Future<?> pekerjaan;
    private int nomorPekerjaan = 0;

    /** Dipakai aplikasi. SavedStateHandle diisi otomatis. */
    public HitungViewModel(@NonNull SavedStateHandle simpanan) {
        this(simpanan, Executors.newSingleThreadExecutor());
    }

    /** Dipakai unit test, supaya bisa menunggu pekerjaannya selesai. */
    HitungViewModel(SavedStateHandle simpanan, ExecutorService executor) {
        this.simpanan = simpanan;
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
            int jumlah = PenghitungPrima.hitung(batas, persen ->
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
        executor.shutdownNow();
    }
}
