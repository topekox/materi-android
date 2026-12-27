package id.belajarandroid.cuaca

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.create
import retrofit2.http.GET
import retrofit2.http.Query

private const val SEKARANG =
    "temperature_2m,relative_humidity_2m,weather_code,wind_speed_10m"

interface LayananCuaca {
    /** [lintang] dan [bujur] berisi beberapa angka yang dipisah koma, satu untuk setiap kota. */
    @GET("v1/forecast?current=$SEKARANG&daily=temperature_2m_max&forecast_days=5&timezone=auto")
    suspend fun ambil(
        @Query("latitude") lintang: String,
        @Query("longitude") bujur: String
    ): List<JawabanCuaca>
}

private val json = Json { ignoreUnknownKeys = true }

fun buatLayananCuaca(alamat: String): LayananCuaca =
    Retrofit.Builder()
        .baseUrl(alamat)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create()

/** Dibuat sekali saat pertama dipakai, lalu dipakai terus. */
val layananCuaca: LayananCuaca by lazy { buatLayananCuaca("https://api.open-meteo.com/") }
