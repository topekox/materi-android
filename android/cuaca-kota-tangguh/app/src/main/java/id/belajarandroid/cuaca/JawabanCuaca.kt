package id.belajarandroid.cuaca

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Bentuknya mengikuti JSON dari Open-Meteo. Hanya bagian yang dipakai yang ditulis.

@Serializable
data class JawabanCuaca(
    @SerialName("current") val sekarang: CuacaSekarang,
    @SerialName("daily") val harian: CuacaHarian
)

@Serializable
data class CuacaSekarang(
    @SerialName("temperature_2m") val suhu: Double,
    @SerialName("relative_humidity_2m") val kelembapan: Int,
    @SerialName("weather_code") val kode: Int,
    @SerialName("wind_speed_10m") val angin: Double
)

@Serializable
data class CuacaHarian(
    @SerialName("time") val tanggal: List<String>,
    @SerialName("temperature_2m_max") val suhuTertinggi: List<Double>
)
