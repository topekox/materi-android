package id.belajarandroid.tugas

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private const val SATU_HARI = 24 * 60 * 60 * 1000L
private val indonesia = Locale.forLanguageTag("id-ID")
private val utc = TimeZone.getTimeZone("UTC")

/** DatePicker memberi tengah malam UTC. Ambil tanggalnya, lalu pakai jam setempat. */
fun gabungkan(
    tanggalUtc: Long,
    jam: Int,
    menit: Int,
    zona: TimeZone = TimeZone.getDefault()
): Long {
    val tanggal = Calendar.getInstance(utc).apply { timeInMillis = tanggalUtc }
    return Calendar.getInstance(zona).apply {
        clear()
        set(
            tanggal.get(Calendar.YEAR),
            tanggal.get(Calendar.MONTH),
            tanggal.get(Calendar.DAY_OF_MONTH),
            jam,
            menit
        )
    }.timeInMillis
}

/** Kebalikan dari gabungkan: tanggal setempat dalam bentuk yang dimengerti DatePicker. */
fun tanggalUtc(waktu: Long, zona: TimeZone = TimeZone.getDefault()): Long =
    hariKe(waktu, zona) * SATU_HARI

fun labelWaktu(
    waktu: Long,
    sekarang: Long,
    zona: TimeZone = TimeZone.getDefault()
): String {
    val hari = when (hariKe(waktu, zona) - hariKe(sekarang, zona)) {
        -1L -> "Kemarin"
        0L -> "Hari ini"
        1L -> "Besok"
        else -> format("d MMM yyyy", waktu, zona)
    }
    return "$hari, ${format("HH.mm", waktu, zona)}"
}

/** Nomor hari menurut jam setempat. */
fun hariKe(waktu: Long, zona: TimeZone = TimeZone.getDefault()): Long =
    (waktu + zona.getOffset(waktu)).floorDiv(SATU_HARI)

private fun format(pola: String, waktu: Long, zona: TimeZone): String =
    SimpleDateFormat(pola, indonesia).apply { timeZone = zona }.format(Date(waktu))
