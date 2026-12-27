package id.belajarandroid.cuaca

import kotlin.math.roundToInt

data class Cuaca(
    val id: Int,
    val kota: String,
    val suhu: Int,
    val keadaan: String,
    val kelembapan: Int,
    val angin: Int,
    val perkiraan: List<Pair<String, Int>>
)

private val hari = listOf("Senin", "Selasa", "Rabu", "Kamis", "Jumat")

private fun cuaca(id: Int, kota: String, suhu: Int, keadaan: String, lembap: Int, angin: Int) =
    Cuaca(
        id = id,
        kota = kota,
        suhu = suhu,
        keadaan = keadaan,
        kelembapan = lembap,
        angin = angin,
        perkiraan = hari.mapIndexed { nomor, nama -> nama to suhu + (nomor * id) % 4 - 1 }
    )

// Data contoh, bukan cuaca sebenarnya.
val semuaCuaca = listOf(
    cuaca(id = 1, kota = "Jakarta", suhu = 32, keadaan = "Berawan", lembap = 74, angin = 12),
    cuaca(id = 2, kota = "Bandung", suhu = 24, keadaan = "Hujan ringan", lembap = 86, angin = 8),
    cuaca(id = 3, kota = "Yogyakarta", suhu = 30, keadaan = "Cerah", lembap = 68, angin = 10),
    cuaca(id = 4, kota = "Surabaya", suhu = 33, keadaan = "Cerah", lembap = 65, angin = 15),
    cuaca(id = 5, kota = "Denpasar", suhu = 29, keadaan = "Berawan", lembap = 78, angin = 18),
    cuaca(id = 6, kota = "Makassar", suhu = 31, keadaan = "Hujan ringan", lembap = 80, angin = 14)
)

/** Datanya selalu Celsius. Yang berubah hanya tulisannya. */
fun tulisSuhu(celsius: Int, fahrenheit: Boolean): String =
    if (fahrenheit) "${(celsius * 1.8 + 32).roundToInt()}°F" else "$celsius°C"
