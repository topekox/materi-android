package id.belajarandroid.bukutamu

import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Test

private val jakarta = TimeZone.getTimeZone("Asia/Jakarta")
private const val MENIT = 60_000L

/** 28 Desember 2026, 00.00 waktu Jakarta. */
private const val TENGAH_MALAM = 1_798_390_800_000

class TanggalTest {
    @Test
    fun gantiHariTepatTengahMalam() {
        val sekarang = TENGAH_MALAM + MENIT
        assertEquals("Hari ini", labelHari(TENGAH_MALAM, sekarang, jakarta))
        assertEquals("Kemarin", labelHari(TENGAH_MALAM - MENIT, sekarang, jakarta))
    }

    @Test
    fun hariLamaMemakaiTanggal() {
        val duaHariLalu = TENGAH_MALAM - 24 * 60 * MENIT - MENIT
        assertEquals("26 Desember 2026", labelHari(duaHariLalu, TENGAH_MALAM, jakarta))
    }

    @Test
    fun jamMengikutiZonaWaktu() {
        assertEquals("00.00", jam(TENGAH_MALAM, jakarta))
        assertEquals("02.00", jam(TENGAH_MALAM, TimeZone.getTimeZone("Asia/Jayapura")))
    }
}
