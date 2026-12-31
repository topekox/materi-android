package id.belajarandroid.absensi

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val indonesia = Locale.forLanguageTag("id-ID")

/** Bentuk yang disimpan, misalnya "2026-12-28". */
fun tanggalDari(waktu: Long): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(waktu))

/** Bentuk yang dibaca orang, misalnya "Senin, 28 Desember 2026". */
fun teksTanggal(tanggal: String): String =
    SimpleDateFormat("EEEE, d MMMM yyyy", indonesia).format(baca(tanggal))

fun teksJam(waktu: Long): String = SimpleDateFormat("HH.mm", indonesia).format(Date(waktu))

fun geserTanggal(tanggal: String, hari: Int): String {
    val kalender = Calendar.getInstance()
    kalender.time = baca(tanggal)
    kalender.add(Calendar.DAY_OF_MONTH, hari)
    return tanggalDari(kalender.timeInMillis)
}

private fun baca(tanggal: String): Date =
    requireNotNull(SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(tanggal))
