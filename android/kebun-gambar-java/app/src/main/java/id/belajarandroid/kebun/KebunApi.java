package id.belajarandroid.kebun;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;

/** Daftar permintaan ke server. Isinya ditulis oleh Retrofit. */
public interface KebunApi {

    @GET("tanaman")
    Call<List<Tanaman>> semua();

    @POST("tanaman")
    Call<Tanaman> tambah(@Body TanamanKiriman kiriman);

    @PUT("tanaman/{id}")
    Call<Tanaman> ubah(@Path("id") long id, @Body TanamanKiriman kiriman);

    @DELETE("tanaman/{id}")
    Call<Void> hapus(@Path("id") long id);
}
