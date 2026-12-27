package id.belajarandroid.tugas

import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Test

private val jakarta = TimeZone.getTimeZone("Asia/Jakarta")
private val newYork = TimeZone.getTimeZone("America/New_York")
private const val MENIT = 60_000L

/** 28 Desember 2026, 00.00 UTC, seperti yang diberikan DatePicker. */
private const val TANGGAL_28 = 1_798_416_000_000

class WaktuTest {
    @Test
    fun tanggalTidakBergeserDiZonaManaPun() {
        for (zona in listOf(jakarta, newYork)) {
            val waktu = gabungkan(TANGGAL_28, jam = 0, menit = 30, zona = zona)
            assertEquals(TANGGAL_28, tanggalUtc(waktu, zona))
            assertEquals("Hari ini, 00.30", labelWaktu(waktu, waktu, zona))
        }
    }

    @Test
    fun jamYangDipilihAdalahJamSetempat() {
        // Pukul 09.00 di Jakarta sama dengan 02.00 UTC.
        assertEquals(TANGGAL_28 + 120 * MENIT, gabungkan(TANGGAL_28, 9, 0, jakarta))
    }

    @Test
    fun labelBergantiTepatTengahMalam() {
        val sekarang = gabungkan(TANGGAL_28, 0, 0, jakarta)
        assertEquals("Kemarin, 23.59", labelWaktu(sekarang - MENIT, sekarang, jakarta))
        assertEquals("Hari ini, 23.59", labelWaktu(sekarang + 1439 * MENIT, sekarang, jakarta))
        assertEquals("Besok, 00.00", labelWaktu(sekarang + 1440 * MENIT, sekarang, jakarta))
        assertEquals("30 Des 2026, 00.00", labelWaktu(sekarang + 2880 * MENIT, sekarang, jakarta))
    }
}
