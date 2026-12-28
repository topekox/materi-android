package id.belajarandroid.restoran

import java.util.concurrent.TimeUnit
import kotlinx.serialization.json.Json
import okhttp3.Call
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.create
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface LayananRestoran {
    @GET("menu")
    suspend fun menu(): List<Menu>

    @POST("pesanan")
    suspend fun pesan(@Body pesanan: PesananBaru): Pesanan

    @GET("pesanan/{id}")
    suspend fun pesanan(@Path("id") id: String): Pesanan

    @POST("pesanan/{id}/batal")
    suspend fun batalkan(@Path("id") id: String): Pesanan
}

val jsonRestoran = Json { ignoreUnknownKeys = true }

fun buatLayananRestoran(alamat: String): LayananRestoran =
    buatRetrofit(alamat, klienDasar().build()).create()

fun klienDasar(): OkHttpClient.Builder =
    OkHttpClient.Builder().callTimeout(10, TimeUnit.SECONDS)

fun buatRetrofit(alamat: String, klien: Call.Factory): Retrofit =
    Retrofit.Builder()
        .baseUrl(alamat)
        .callFactory(klien)
        .addConverterFactory(jsonRestoran.asConverterFactory("application/json".toMediaType()))
        .build()

/** "/gambar/es-teh.png" menjadi alamat lengkap. */
fun Menu.alamatGambar(): String = BuildConfig.ALAMAT_SERVER.trimEnd('/') + gambar
