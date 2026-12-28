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
    private final MutableLiveData<List<Tanaman>> daftar = new MutableLiveData<>();
    private final MutableLiveData<Boolean> memuat = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> gagal = new MutableLiveData<>(false);

    private Call<List<Tanaman>> panggilan;

    public KebunViewModel() {
        this(KlienKebun.api());
    }

    /** Dipakai unit test, supaya servernya bisa diganti. */
    KebunViewModel(KebunApi api) {
        this.api = api;
        muat();
    }

    public LiveData<List<Tanaman>> daftar() {
        return daftar;
    }

    public LiveData<Boolean> memuat() {
        return memuat;
    }

    public LiveData<Boolean> gagal() {
        return gagal;
    }

    public void muat() {
        if (panggilan != null) {
            panggilan.cancel();
        }
        memuat.setValue(true);
        panggilan = api.semua();
        panggilan.enqueue(new Callback<>() {
            @Override
            public void onResponse(Call<List<Tanaman>> call, Response<List<Tanaman>> jawaban) {
                memuat.setValue(false);
                gagal.setValue(!jawaban.isSuccessful());
                if (jawaban.isSuccessful()) {
                    daftar.setValue(jawaban.body());
                }
            }

            @Override
            public void onFailure(Call<List<Tanaman>> call, Throwable galat) {
                if (call == panggilan) {
                    memuat.setValue(false);
                    gagal.setValue(true);
                }
            }
        });
    }

    /** Jawabannya tidak dibutuhkan lagi setelah layar ditutup. */
    @Override
    protected void onCleared() {
        if (panggilan != null) {
            panggilan.cancel();
        }
    }
}
