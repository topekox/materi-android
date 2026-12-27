package id.belajarandroid.cuaca

import java.util.concurrent.TimeUnit
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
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

/** Satu permintaan paling lama 10 detik, sejak dikirim sampai jawabannya selesai dibaca. */
private val klien = OkHttpClient.Builder()
    .callTimeout(10, TimeUnit.SECONDS)
    .build()

fun buatLayananCuaca(alamat: String): LayananCuaca =
    Retrofit.Builder()
        .baseUrl(alamat)
        .client(klien)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create()
