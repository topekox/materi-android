package id.belajarandroid.kebun;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;

/** Daftar permintaan ke server. Isinya ditulis oleh Retrofit. */
public interface KebunApi {

    @GET("tanaman")
    Call<List<Tanaman>> semua();
}
