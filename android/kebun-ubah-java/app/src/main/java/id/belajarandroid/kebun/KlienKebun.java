package id.belajarandroid.kebun;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/** Membuat penghubung ke server. */
public final class KlienKebun {

    /** Komputer sendiri, lewat adb reverse. Wajib diakhiri garis miring. */
    static final String ALAMAT = "http://127.0.0.1:8080/";

    private static KebunApi satuSatunya;

    private KlienKebun() {
    }

    /** Seluruh aplikasi memakai objek yang sama. */
    public static synchronized KebunApi api() {
        if (satuSatunya == null) {
            satuSatunya = buat(ALAMAT);
        }
        return satuSatunya;
    }

    static KebunApi buat(String alamat) {
        return new Retrofit.Builder()
                .baseUrl(alamat)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(KebunApi.class);
    }
}
