package id.belajarandroid.bukutamu

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private const val SATU_HARI = 24 * 60 * 60 * 1000L
private val indonesia = Locale.forLanguageTag("id")

fun jam(waktu: Long, zona: TimeZone = TimeZone.getDefault()): String =
    format("HH.mm", waktu, zona)

fun labelHari(
    waktu: Long,
    sekarang: Long,
    zona: TimeZone = TimeZone.getDefault()
): String = when (hariKe(sekarang, zona) - hariKe(waktu, zona)) {
    0L -> "Hari ini"
    1L -> "Kemarin"
    else -> format("d MMMM yyyy", waktu, zona)
}

/** Nomor hari menurut jam setempat, supaya pergantiannya tepat tengah malam. */
fun hariKe(waktu: Long, zona: TimeZone = TimeZone.getDefault()): Long =
    (waktu + zona.getOffset(waktu)).floorDiv(SATU_HARI)

private fun format(pola: String, waktu: Long, zona: TimeZone): String =
    SimpleDateFormat(pola, indonesia).apply { timeZone = zona }.format(Date(waktu))
