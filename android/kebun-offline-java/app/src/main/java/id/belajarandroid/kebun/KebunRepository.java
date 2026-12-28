package id.belajarandroid.kebun;

import android.content.SharedPreferences;

import androidx.lifecycle.LiveData;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.function.Consumer;

import javax.inject.Inject;
import javax.inject.Singleton;

import retrofit2.Response;

/** Layar membaca dari Room. Server hanya mengisi Room. */
@Singleton
public class KebunRepository {

    private static final String KUNCI_TERAKHIR = "terakhir";

    private final KebunApi api;
    private final TanamanDao dao;
    private final SharedPreferences catatan;
    private final Executor latarBelakang;

    @Inject
    public KebunRepository(KebunApi api, TanamanDao dao, SharedPreferences catatan,
            Executor latarBelakang) {
        this.api = api;
        this.dao = dao;
        this.catatan = catatan;
        this.latarBelakang = latarBelakang;
    }

    public LiveData<List<Tanaman>> daftar() {
        return dao.semua();
    }

    /** Waktu data terakhir diambil dari server, atau 0 kalau belum pernah. */
    public long terakhirDiperbarui() {
        return catatan.getLong(KUNCI_TERAKHIR, 0);
    }

    /** Hasilnya null kalau berhasil. Dipanggil di thread latar belakang. */
    public void segarkan(Consumer<Pesan> saatSelesai) {
        latarBelakang.execute(() -> saatSelesai.accept(ambilDanSimpan()));
    }

    private Pesan ambilDanSimpan() {
        try {
            Response<List<Tanaman>> jawaban = api.semua().execute();
            if (!jawaban.isSuccessful() || jawaban.body() == null) {
                return PembacaGalat.dari(jawaban);
            }
            dao.ganti(jawaban.body());
            catatan.edit().putLong(KUNCI_TERAKHIR, System.currentTimeMillis()).apply();
            return null;
        } catch (IOException | RuntimeException e) {
            return PembacaGalat.dari(e);
        }
    }
}
