package id.belajarandroid.restoranjava;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;

public interface RestoranApi {

    @GET("menu")
    Call<List<Hidangan>> menu();

    @POST("pesanan")
    Call<Pesanan> pesan(@Body PesananBaru pesanan);

    @GET("pesanan/{id}")
    Call<Pesanan> pesanan(@Path("id") String id);

    @POST("pesanan/{id}/batal")
    Call<Pesanan> batalkan(@Path("id") String id);
}
