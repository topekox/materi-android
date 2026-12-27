package id.belajarandroid.cuaca

import androidx.room3.ColumnTypeConverter
import androidx.room3.Entity
import androidx.room3.PrimaryKey
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Entity(tableName = "cuaca")
data class Cuaca(
    @PrimaryKey val id: Int,
    val kota: String,
    val suhu: Int,
    val keadaan: String,
    val kelembapan: Int,
    val angin: Int,
    val perkiraan: List<Perkiraan>,
    /** Waktu data ini diambil dari server. */
    val diambil: Long
)

@Serializable
data class Perkiraan(val hari: String, val suhu: Int)

/** Satu kolom hanya bisa berisi satu nilai, jadi daftarnya disimpan sebagai teks JSON. */
object PengubahPerkiraan {
    @ColumnTypeConverter
    fun keTeks(perkiraan: List<Perkiraan>): String = Json.encodeToString(perkiraan)

    @ColumnTypeConverter
    fun keDaftar(teks: String): List<Perkiraan> = Json.decodeFromString(teks)
}

/** Mengubah jawaban server menjadi data yang siap disimpan dan ditampilkan. */
fun JawabanCuaca.jadiCuaca(kota: Kota, diambil: Long) = Cuaca(
    id = kota.id,
    kota = kota.nama,
    suhu = sekarang.suhu.roundToInt(),
    keadaan = tulisKeadaan(sekarang.kode),
    kelembapan = sekarang.kelembapan,
    angin = sekarang.angin.roundToInt(),
    perkiraan = harian.tanggal.zip(harian.suhuTertinggi) { tanggal, suhu ->
        Perkiraan(hari = namaHari(tanggal), suhu = suhu.roundToInt())
    },
    diambil = diambil
)

/** "Diperbarui 12.30" untuk hari ini, "Diperbarui 26 Des, 12.30" untuk hari lain. */
fun tulisDiperbarui(diambil: Long, sekarang: Long): String {
    val indonesia = Locale.forLanguageTag("id")
    val hari = SimpleDateFormat("yyyyMMdd", Locale.US)
    val hariIni = hari.format(Date(diambil)) == hari.format(Date(sekarang))
    val pola = if (hariIni) "HH.mm" else "d MMM, HH.mm"
    return "Diperbarui ${SimpleDateFormat(pola, indonesia).format(Date(diambil))}"
}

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
