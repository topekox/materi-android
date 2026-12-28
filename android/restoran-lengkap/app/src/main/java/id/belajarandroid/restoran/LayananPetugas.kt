package id.belajarandroid.restoran

import retrofit2.create
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface LayananPetugas {
    @POST("masuk")
    suspend fun masuk(@Body masuk: Masuk): HasilMasuk

    @GET("pesanan")
    suspend fun pesanan(@Query("status") status: String): List<Pesanan>

    @PATCH("pesanan/{id}")
    suspend fun ubahStatus(@Path("id") id: String, @Body ubah: UbahStatus): Pesanan

    @PATCH("menu/{id}")
    suspend fun ubahMenu(@Path("id") id: Int, @Body ubah: UbahMenu): Menu

    @POST("pembayaran")
    suspend fun bayar(@Body pembayaran: Pembayaran): Struk
}

fun buatLayananPetugas(alamat: String, sesi: Sesi): LayananPetugas {
    val biasa = klienDasar()
        .addInterceptor { rantai ->
            val permintaan = rantai.request().newBuilder()
            sesi.token?.let { permintaan.header("Authorization", "Bearer $it") }
            rantai.proceed(permintaan.build())
        }
        .build()
    // Pembayaran (POST) tidak boleh dikirim ulang diam-diam oleh OkHttp.
    val sekaliSaja = biasa.newBuilder().retryOnConnectionFailure(false).build()

    return buatRetrofit(alamat) { permintaan ->
        val klien = if (permintaan.method == "POST") sekaliSaja else biasa
        klien.newCall(permintaan)
    }.create()
}
