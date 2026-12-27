package id.belajarandroid.cuaca

import kotlinx.coroutines.test.runTest
import kotlinx.serialization.SerializationException
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Rule
import org.junit.Test
import retrofit2.HttpException

class CuacaRepositoryOnlineTest {
    @get:Rule
    val server = MockWebServer()

    private val repository by lazy {
        CuacaRepositoryOnline(buatLayananCuaca(server.url("/").toString()))
    }

    private fun satuKota(suhu: Double) = """
        {
          "elevation": 15.0,
          "current": {
            "time": "2026-12-27T11:15", "temperature_2m": $suhu,
            "relative_humidity_2m": 75, "weather_code": 53, "wind_speed_10m": 10.8
          },
          "daily": {
            "time": ["2026-12-27", "2026-12-28"], "temperature_2m_max": [29.8, 31.4]
          }
        }
    """

    @Test
    fun jawabanServerMenjadiCuaca() = runTest {
        server.enqueue(MockResponse().setBody("[${satuKota(29.7)}, ${satuKota(24.2)}]"))

        val hasil = repository.ambilCuaca()

        assertEquals(
            Cuaca(1, "Jakarta", 30, "Gerimis", 75, 11, listOf("Minggu" to 30, "Senin" to 31)),
            hasil[0]
        )
        assertEquals("Bandung" to 24, hasil[1].kota to hasil[1].suhu)
    }

    @Test
    fun semuaKotaDikirimDalamSatuPermintaan() = runTest {
        server.enqueue(MockResponse().setBody("[]"))
        repository.ambilCuaca()

        val alamat = checkNotNull(server.takeRequest().requestUrl)
        assertEquals("/v1/forecast", alamat.encodedPath)
        assertEquals("-6.2,-6.92,-7.8,-7.25,-8.65,-5.15", alamat.queryParameter("latitude"))
        assertEquals("5", alamat.queryParameter("forecast_days"))
        assertEquals(1, server.requestCount)
    }

    @Test
    fun kodeKesalahanMenjadiHttpException() = runTest {
        server.enqueue(MockResponse().setResponseCode(500))
        try {
            repository.ambilCuaca()
            fail("Seharusnya gagal")
        } catch (e: HttpException) {
            assertEquals(500, e.code())
        }
    }

    @Test
    fun bagianYangHilangDitolak() = runTest {
        server.enqueue(MockResponse().setBody("""[{"current": {}}]"""))
        try {
            repository.ambilCuaca()
            fail("Seharusnya gagal")
        } catch (e: SerializationException) {
            // Sesuai harapan.
        }
    }
}
