package id.belajarandroid.restoranjava;

import java.io.IOException;

import retrofit2.Call;
import retrofit2.Response;

/** Tiga kemungkinan setelah bertanya ke server. */
public sealed interface Hasil<T> {

    record Berhasil<T>(T data) implements Hasil<T> {
    }

    /** Server menjawab "tidak". Mengirim ulang permintaan yang sama tidak ada gunanya. */
    record Ditolak<T>(int kode, Pesan pesan) implements Hasil<T> {
    }

    /** Tidak ada jawaban yang bisa dipakai. Permintaannya mungkin sampai, mungkin juga tidak. */
    record TidakPasti<T>(Pesan pesan) implements Hasil<T> {
    }

    /** Menunggu jawaban server, jadi panggil di thread latar belakang. */
    static <T> Hasil<T> dari(Call<T> panggilan) {
        try {
            Response<T> jawaban = panggilan.execute();
            if (jawaban.isSuccessful() && jawaban.body() != null) {
                return new Berhasil<>(jawaban.body());
            }
            Pesan pesan = PembacaGalat.dari(jawaban);
            boolean ditolak = jawaban.code() >= 400 && jawaban.code() < 500;
            return ditolak ? new Ditolak<>(jawaban.code(), pesan) : new TidakPasti<>(pesan);
        } catch (IOException | RuntimeException e) {
            return new TidakPasti<>(PembacaGalat.dari(e));
        }
    }

    /** Null kalau berhasil. */
    default Pesan masalah() {
        if (this instanceof Ditolak<T> ditolak) {
            return ditolak.pesan();
        }
        return this instanceof TidakPasti<T> tidakPasti ? tidakPasti.pesan() : null;
    }
}
