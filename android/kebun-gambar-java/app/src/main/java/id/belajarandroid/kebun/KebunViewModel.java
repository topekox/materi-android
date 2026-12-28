package id.belajarandroid.kebun;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class KebunViewModel extends ViewModel {

    private final KebunApi api;
    private final MutableLiveData<KeadaanDaftar> keadaan = new MutableLiveData<>();
    private final MutableLiveData<Pesan> gagalMenyegarkan = new MutableLiveData<>();

    private Call<List<Tanaman>> panggilan;

    public KebunViewModel() {
        this(KlienKebun.api());
    }

    KebunViewModel(KebunApi api) {
        this.api = api;
    }

    public LiveData<KeadaanDaftar> keadaan() {
        return keadaan;
    }

    /** Terisi kalau pemuatan ulang gagal, sementara daftar lama masih tampil. */
    public LiveData<Pesan> gagalMenyegarkan() {
        return gagalMenyegarkan;
    }

    public void pesanSudahTampil() {
        gagalMenyegarkan.setValue(null);
    }

    public void muat() {
        if (panggilan != null) {
            panggilan.cancel();
        }
        List<Tanaman> lama = daftarSekarang();
        keadaan.setValue(lama == null
                ? new KeadaanDaftar.Memuat() : new KeadaanDaftar.Berhasil(lama, true));
        panggilan = api.semua();
        panggilan.enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<List<Tanaman>> call, Response<List<Tanaman>> jawaban) {
                if (jawaban.isSuccessful() && jawaban.body() != null) {
                    keadaan.setValue(new KeadaanDaftar.Berhasil(jawaban.body(), false));
                } else {
                    gagal(PembacaGalat.dari(jawaban));
                }
            }

            @Override
            public void onFailure(Call<List<Tanaman>> call, Throwable galat) {
                // Bukan isCanceled(), karena batas waktu juga membatalkan permintaan.
                if (call == panggilan) {
                    gagal(PembacaGalat.dari(galat));
                }
            }
        });
    }

    /** Daftar yang sudah tampil tidak dibuang hanya karena pemuatan ulangnya gagal. */
    private void gagal(Pesan pesan) {
        List<Tanaman> lama = daftarSekarang();
        if (lama == null) {
            keadaan.setValue(new KeadaanDaftar.Gagal(pesan));
        } else {
            keadaan.setValue(new KeadaanDaftar.Berhasil(lama, false));
            gagalMenyegarkan.setValue(pesan);
        }
    }

    private List<Tanaman> daftarSekarang() {
        return keadaan.getValue() instanceof KeadaanDaftar.Berhasil berhasil
                ? berhasil.daftar() : null;
    }

    @Override
    protected void onCleared() {
        if (panggilan != null) {
            panggilan.cancel();
        }
    }
}
