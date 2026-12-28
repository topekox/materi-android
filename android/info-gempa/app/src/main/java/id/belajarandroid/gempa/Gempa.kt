package id.belajarandroid.gempa

import androidx.room3.Entity
import androidx.room3.PrimaryKey
import java.text.NumberFormat
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

enum class Jenis(val label: String, val alamat: String) {
    BESAR("M 5,0 ke atas", "m5"),
    DIRASAKAN("Dirasakan", "dirasakan")
}

@Entity(tableName = "gempa")
data class Gempa(
    @PrimaryKey val id: String,
    val jenis: Jenis,
    val waktu: Long,
    val lintang: Double,
    val bujur: Double,
    val magnitudo: Double,
    val kedalaman: Int,
    val wilayah: String,
    val potensi: String?,
    val dirasakan: String?
)

/** Kapan sebuah daftar terakhir berhasil diambil. */
@Entity(tableName = "pembaruan")
data class Pembaruan(@PrimaryKey val jenis: Jenis, val waktu: Long)

/** Satu data yang rusak menghasilkan null, supaya gempa lainnya tetap tampil. */
fun GempaBmkg.keGempa(jenis: Jenis): Gempa? {
    val titik = koordinat.split(",").mapNotNull { it.trim().toDoubleOrNull() }
    if (titik.size != 2 || titik[0] !in -90.0..90.0 || titik[1] !in -180.0..180.0) return null

    return Gempa(
        id = "$jenis $waktu $koordinat",
        jenis = jenis,
        waktu = bacaWaktu(waktu) ?: return null,
        lintang = titik[0],
        bujur = titik[1],
        magnitudo = magnitudo.toDoubleOrNull() ?: return null,
        kedalaman = kedalaman.removeSuffix("km").trim().toIntOrNull() ?: return null,
        wilayah = wilayah.trim(),
        potensi = potensi?.trim()?.ifEmpty { null },
        dirasakan = dirasakan?.trim()?.ifEmpty { null }
    )
}

/** "2026-12-27T04:03:09+00:00" menjadi milidetik. */
private fun bacaWaktu(teks: String): Long? = try {
    SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.US).parse(teks)?.time
} catch (_: ParseException) {
    null
}

private val indonesia = Locale.forLanguageTag("id-ID")

/** 5.0 menjadi "5,0". */
fun teksMagnitudo(magnitudo: Double): String =
    NumberFormat.getNumberInstance(indonesia).apply {
        minimumFractionDigits = 1
        maximumFractionDigits = 1
    }.format(magnitudo)

/** Ditampilkan menurut zona waktu HP, lengkap dengan nama zonanya. */
fun teksWaktu(waktu: Long, zona: TimeZone = TimeZone.getDefault()): String =
    SimpleDateFormat("d MMM yyyy, HH.mm z", indonesia).apply { timeZone = zona }.format(Date(waktu))

enum class Golongan(val label: String, val warna: Long) {
    DANGKAL("Dangkal, kurang dari 60 km", 0xFFD32F2F),
    MENENGAH("Menengah, 60 sampai 300 km", 0xFFF57C00),
    DALAM("Dalam, lebih dari 300 km", 0xFF1976D2)
}

fun golongan(kedalaman: Int): Golongan = when {
    kedalaman < 60 -> Golongan.DANGKAL
    kedalaman <= 300 -> Golongan.MENENGAH
    else -> Golongan.DALAM
}
