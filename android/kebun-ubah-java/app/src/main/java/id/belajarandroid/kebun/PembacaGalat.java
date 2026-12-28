package id.belajarandroid.kebun;

import android.util.Log;

import androidx.annotation.Keep;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;

import java.io.IOException;

import okhttp3.ResponseBody;
import retrofit2.Response;

/** Mengubah kegagalan menjadi pesan yang bisa dibaca pengguna. */
final class PembacaGalat {

    /** Bentuk jawaban gagal dari server: {"pesan": "..."} */
    @Keep
    private record JawabanGagal(String pesan) {
    }

    private PembacaGalat() {
    }

    /** Server menjawab, tetapi menolak. */
    static Pesan dari(Response<?> jawaban) {
        try (ResponseBody isi = jawaban.errorBody()) {
            if (isi != null) {
                JawabanGagal gagal = new Gson().fromJson(isi.string(), JawabanGagal.class);
                if (gagal != null && gagal.pesan() != null) {
                    return Pesan.server(gagal.pesan());
                }
            }
        } catch (IOException | JsonParseException e) {
            Log.w("Kebun", "Jawaban gagal tidak bisa dibaca", e);
        }
        return Pesan.kode(jawaban.code());
    }
}
