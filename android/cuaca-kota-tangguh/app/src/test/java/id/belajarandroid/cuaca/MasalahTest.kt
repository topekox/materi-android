package id.belajarandroid.cuaca

import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

@OptIn(ExperimentalCoroutinesApi::class)
class MasalahTest {
    private fun http(kode: Int) =
        HttpException(Response.error<Unit>(kode, "".toResponseBody(null)))

    @Test
    fun setiapKesalahanPunyaPesan() {
        assertEquals(Masalah.INTERNET, IOException().jadiMasalah())
        assertEquals(Masalah.SERVER, http(503).jadiMasalah())
        assertEquals(Masalah.TERLALU_SERING, http(429).jadiMasalah())
        assertEquals(Masalah.APLIKASI, http(404).jadiMasalah())
        assertNull(CancellationException().jadiMasalah())
    }

    @Test
    fun gangguanSementaraDiulang() = runTest {
        var percobaan = 0
        val hasil = denganUlang {
            percobaan++
            if (percobaan < 3) throw IOException() else "berhasil"
        }
        assertEquals("berhasil", hasil)
        assertEquals(3, percobaan)
        assertEquals(3_000, currentTime) // Jeda 1 detik, lalu 2 detik.
    }

    @Test
    fun permintaanYangSalahTidakDiulang() {
        var percobaan = 0
        assertThrows(HttpException::class.java) {
            runTest {
                denganUlang {
                    percobaan++
                    throw http(404)
                }
            }
        }
        assertEquals(1, percobaan)
    }
}
