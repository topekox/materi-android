package id.belajarandroid.kebun;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/** Membuat penghubung ke server. */
public final class KlienKebun {

    /** Komputer sendiri, lewat adb reverse. Wajib diakhiri garis miring. */
    static final String ALAMAT = "http://127.0.0.1:8080/";

    private KlienKebun() {
    }

    /** Server hanya mengirim "gambar/1.png", jadi alamat depannya ditambahkan di sini. */
    static String alamatGambar(Tanaman tanaman) {
        return ALAMAT + tanaman.gambar();
    }

    static KebunApi buat(String alamat) {
        OkHttpClient klien = new OkHttpClient.Builder()
                .connectTimeout(5, TimeUnit.SECONDS)
                .callTimeout(10, TimeUnit.SECONDS)
                .build();
        return new Retrofit.Builder()
                .baseUrl(alamat)
                .client(klien)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(KebunApi.class);
    }
}
