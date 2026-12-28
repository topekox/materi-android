package id.belajarandroid.kebun;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FormulirViewModel extends ViewModel {

    private final KebunApi api;
    private final MutableLiveData<Boolean> sibuk = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> selesai = new MutableLiveData<>(false);
    private final MutableLiveData<Pesan> galat = new MutableLiveData<>();

    public FormulirViewModel() {
        this(KlienKebun.api());
    }

    FormulirViewModel(KebunApi api) {
        this.api = api;
    }

    public LiveData<Boolean> sibuk() {
        return sibuk;
    }

    public LiveData<Boolean> selesai() {
        return selesai;
    }

    public LiveData<Pesan> galat() {
        return galat;
    }

    /** Id 0 berarti tanaman baru. */
    public void simpan(long id, TanamanKiriman kiriman) {
        kirim(id == 0 ? api.tambah(kiriman) : api.ubah(id, kiriman), false);
    }

    public void hapus(long id) {
        kirim(api.hapus(id), true);
    }

    /** Selama sibuk, permintaan kedua diabaikan supaya tidak terkirim dua kali. */
    private <T> void kirim(Call<T> panggilan, boolean menghapus) {
        if (Boolean.TRUE.equals(sibuk.getValue())) {
            return;
        }
        sibuk.setValue(true);
        galat.setValue(null);
        panggilan.enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<T> call, Response<T> jawaban) {
                sibuk.setValue(false);
                boolean sudahTidakAda = menghapus && jawaban.code() == 404;
                if (jawaban.isSuccessful() || sudahTidakAda) {
                    selesai.setValue(true);
                } else {
                    galat.setValue(PembacaGalat.dari(jawaban));
                }
            }

            @Override
            public void onFailure(Call<T> call, Throwable penyebab) {
                sibuk.setValue(false);
                galat.setValue(Pesan.sumber(R.string.tidak_terhubung));
            }
        });
    }
}
