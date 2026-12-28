package id.belajarandroid.restoranjava;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

final class KlienRestoran {

    /** Komputer sendiri, lewat adb reverse. */
    static final String ALAMAT = "http://127.0.0.1:8080";

    private KlienRestoran() {
    }

    /** Server mengirim "/gambar/es-teh.png", jadi alamat depannya ditambahkan di sini. */
    static String alamatGambar(Hidangan hidangan) {
        return ALAMAT + hidangan.gambar();
    }

    static RestoranApi buat(String alamat) {
        OkHttpClient klien = new OkHttpClient.Builder()
                .callTimeout(10, TimeUnit.SECONDS)
                .build();
        return new Retrofit.Builder()
                .baseUrl(alamat)
                .client(klien)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(RestoranApi.class);
    }
}
