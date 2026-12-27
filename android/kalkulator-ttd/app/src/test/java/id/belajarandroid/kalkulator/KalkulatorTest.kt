package id.belajarandroid.kalkulator

import org.junit.Assert.assertEquals
import org.junit.Test

class KalkulatorTest {
    /** Menekan tombol satu per satu, misalnya "2+3=". */
    private fun tekan(urutan: String, awal: Kalkulator = Kalkulator()): Kalkulator =
        urutan.fold(awal) { keadaan, huruf ->
            keadaan.tekan(
                when (huruf) {
                    in '0'..'9' -> Tombol.Angka(huruf)
                    ',' -> Tombol.Koma
                    '<' -> Tombol.Hapus
                    'C' -> Tombol.Bersihkan
                    '=' -> Tombol.SamaDengan
                    else -> Tombol.Operator(huruf)
                }
            )
        }

    private fun tampil(urutan: String): String = rapikan(tekan(urutan).ekspresi)

    @Test
    fun kaliDanBagiDidahulukan() {
        assertEquals("14", tampil("2+3×4="))
        assertEquals("7", tampil("10−6÷2="))
        assertEquals("8", tampil("8÷2×2="))
    }

    @Test
    fun desimalTepat() {
        assertEquals("0,3", tampil("0,1+0,2="))
        assertEquals("1", tampil("1÷3×3="))
        assertEquals("0,3333333333", tampil("1÷3="))
    }

    @Test
    fun angkaNegatif() {
        assertEquals("−3", tampil("2−5="))
        assertEquals("−1", tampil("2−5=+2="))
        assertEquals("2", tampil("−3+5="))
    }

    @Test
    fun ribuanDiberiTitik() {
        assertEquals("1.250.000", tampil("1250000"))
        assertEquals("12.500,5 + 3", tampil("12500,5+3"))
        assertEquals("999", tampil("999"))
    }

    @Test
    fun masukanAnehTidakMerusak() {
        assertEquals("5 ×", tampil("5+−×"))
        assertEquals("0,5", tampil(",,5"))
        assertEquals("7", tampil("007"))
        assertEquals("5 + 2", tampil("5,+2"))
        assertEquals("", tampil("×÷+="))
        assertEquals("", tampil("−+"))
        assertEquals("123.456.789.012", tampil("1234567890123"))
        assertEquals("", tampil("12<<<"))
        assertEquals(40, tekan("123+".repeat(20)).ekspresi.length)
    }

    @Test
    fun setelahHasil() {
        assertEquals("8", tampil("2+3=8"))
        assertEquals("5 + 4", tampil("2+3=+4"))
        assertEquals("", tampil("2+3=<"))
        assertEquals(1, tekan("2+3===").riwayat.size)
    }

    @Test
    fun pesanKesalahan() {
        assertEquals("Tidak bisa dibagi nol", tekan("5÷0=").pesan)
        assertEquals("Hitungan belum lengkap", tekan("5+=").pesan)
        assertEquals("Hasilnya terlalu besar", tekan("999999999999×999999=").pesan)
        assertEquals(null, tekan("5÷0=<").pesan)
    }

    @Test
    fun pratinjauDanRiwayat() {
        assertEquals("5", tekan("2+3").pratinjau)
        assertEquals("", tekan("23").pratinjau)
        assertEquals("", tekan("2+").pratinjau)
        val akhir = tekan("2+3=C1500×2=")
        assertEquals(listOf("1.500 × 2 = 3.000", "2 + 3 = 5"), akhir.riwayat)
        assertEquals(20, tekan("1+1=".repeat(25)).riwayat.size)
    }

    @Test
    fun komaDiUjungTidakIkutTercatat() {
        assertEquals(listOf("5 + 3 = 8"), tekan("5+3,=").riwayat)
    }
}
