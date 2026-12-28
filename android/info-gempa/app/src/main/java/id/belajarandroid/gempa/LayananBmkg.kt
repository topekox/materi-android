package id.belajarandroid.gempa

import java.util.concurrent.TimeUnit
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.create
import retrofit2.http.GET
import retrofit2.http.Path

@Serializable
data class JawabanBmkg(@SerialName("Infogempa") val info: InfoBmkg)

@Serializable
data class InfoBmkg(val gempa: List<GempaBmkg>)

/** Persis seperti yang dikirim BMKG: semuanya teks, dan dua kolom terakhir tidak selalu ada. */
@Serializable
data class GempaBmkg(
    @SerialName("DateTime") val waktu: String,
    @SerialName("Coordinates") val koordinat: String,
    @SerialName("Magnitude") val magnitudo: String,
    @SerialName("Kedalaman") val kedalaman: String,
    @SerialName("Wilayah") val wilayah: String,
    @SerialName("Potensi") val potensi: String? = null,
    @SerialName("Dirasakan") val dirasakan: String? = null
)

interface LayananBmkg {
    @GET("publik/gempa/{jenis}")
    suspend fun gempa(@Path("jenis") jenis: String): JawabanBmkg
}

val jsonBmkg = Json { ignoreUnknownKeys = true }

fun buatLayananBmkg(alamat: String): LayananBmkg =
    Retrofit.Builder()
        .baseUrl(alamat)
        .client(OkHttpClient.Builder().callTimeout(15, TimeUnit.SECONDS).build())
        .addConverterFactory(jsonBmkg.asConverterFactory("application/json".toMediaType()))
        .build()
        .create()
