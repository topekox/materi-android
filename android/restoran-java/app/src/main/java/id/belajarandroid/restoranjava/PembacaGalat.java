package id.belajarandroid.restoranjava;

import android.util.Log;

import androidx.annotation.Keep;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.google.gson.stream.MalformedJsonException;

import java.io.IOException;
import java.io.InterruptedIOException;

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
            Log.w("Restoran", "Jawaban gagal tidak bisa dibaca", e);
        }
        return Pesan.kode(jawaban.code());
    }

    /** Tidak ada jawaban yang bisa dipakai. */
    static Pesan dari(Throwable galat) {
        Log.w("Restoran", "Permintaan gagal", galat);
        if (galat instanceof InterruptedIOException) {
            return Pesan.sumber(R.string.terlalu_lama);
        }
        // Selain IOException berarti isinya yang salah. MalformedJsonException juga,
        // walaupun ia termasuk IOException.
        if (!(galat instanceof IOException) || galat instanceof MalformedJsonException) {
            return Pesan.sumber(R.string.jawaban_aneh);
        }
        return Pesan.sumber(R.string.tidak_terhubung);
    }
}
