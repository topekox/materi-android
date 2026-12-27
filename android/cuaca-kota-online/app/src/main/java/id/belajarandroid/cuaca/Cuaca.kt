package id.belajarandroid.cuaca

import java.text.SimpleDateFormat
import java.util.Locale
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

/** Mengubah jawaban server menjadi data yang siap ditampilkan. */
fun JawabanCuaca.jadiCuaca(kota: Kota) = Cuaca(
    id = kota.id,
    kota = kota.nama,
    suhu = sekarang.suhu.roundToInt(),
    keadaan = tulisKeadaan(sekarang.kode),
    kelembapan = sekarang.kelembapan,
    angin = sekarang.angin.roundToInt(),
    perkiraan = harian.tanggal.zip(harian.suhuTertinggi) { tanggal, suhu ->
        namaHari(tanggal) to suhu.roundToInt()
    }
)

/** Kode cuaca WMO yang dipakai Open-Meteo. */
fun tulisKeadaan(kode: Int): String = when (kode) {
    0, 1 -> "Cerah"
    2 -> "Cerah berawan"
    3 -> "Berawan"
    45, 48 -> "Berkabut"
    in 51..57 -> "Gerimis"
    61, 66, 80 -> "Hujan ringan"
    63, 81 -> "Hujan sedang"
    65, 67, 82 -> "Hujan lebat"
    in 71..77, 85, 86 -> "Salju"
    in 95..99 -> "Hujan petir"
    else -> "Tidak diketahui"
}

/** "2026-12-27" menjadi "Minggu". */
fun namaHari(tanggal: String): String {
    val waktu = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(tanggal) ?: return tanggal
    return SimpleDateFormat("EEEE", Locale.forLanguageTag("id")).format(waktu)
}

/** Datanya selalu Celsius. Yang berubah hanya tulisannya. */
fun tulisSuhu(celsius: Int, fahrenheit: Boolean): String =
    if (fahrenheit) "${(celsius * 1.8 + 32).roundToInt()}°F" else "$celsius°C"
