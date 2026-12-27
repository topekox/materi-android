package id.belajarandroid.cuaca

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Rule
import org.junit.Test
import retrofit2.HttpException

private class DaoPalsu : CuacaDao {
    val isi = MutableStateFlow(emptyList<Cuaca>())

    override fun semua() = isi
    override suspend fun palingLama() = isi.value.minOfOrNull { it.diambil }
    override suspend fun simpan(daftar: List<Cuaca>) = isi.update { daftar }
}

class CuacaRepositoryTersimpanTest {
    @get:Rule
    val server = MockWebServer()

    private var jam = 1_000_000L
    private val repository by lazy {
        CuacaRepositoryTersimpan(
            layanan = buatLayananCuaca(server.url("/").toString()),
            dao = DaoPalsu(),
            sekarang = { jam }
        )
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

    private fun jawab(suhu: Double) = server.enqueue(MockResponse().setBody("[${satuKota(suhu)}]"))

    private suspend fun suhuTersimpan() = repository.cuaca.first().map { it.suhu }

    @Test
    fun jawabanServerDisimpan() = runTest {
        jawab(suhu = 29.7)
        repository.segarkan(paksa = false)
        assertEquals(
            Cuaca(
                id = 1,
                kota = "Jakarta",
                suhu = 30,
                keadaan = "Gerimis",
                kelembapan = 75,
                angin = 11,
                perkiraan = listOf(Perkiraan("Minggu", 30), Perkiraan("Senin", 31)),
                diambil = jam
            ),
            repository.cuaca.first().single()
        )
    }

    @Test
    fun dataBaruTidakDiambilUlangKecualiDipaksa() = runTest {
        jawab(suhu = 30.0)
        repository.segarkan(paksa = false)

        jam += 14 * 60_000
        repository.segarkan(paksa = false)
        assertEquals(1, server.requestCount)

        jawab(suhu = 31.0)
        repository.segarkan(paksa = true)
        assertEquals(listOf(31), suhuTersimpan())

        jam += 15 * 60_000
        jawab(suhu = 32.0)
        repository.segarkan(paksa = false)
        assertEquals(listOf(32), suhuTersimpan())
    }

    @Test
    fun serverYangSempatRusakDicobaLagi() = runTest {
        repeat(2) { server.enqueue(MockResponse().setResponseCode(503)) }
        jawab(suhu = 30.0)
        repository.segarkan(paksa = false)
        assertEquals(3, server.requestCount)
        assertEquals(listOf(30), suhuTersimpan())
    }

    @Test
    fun kegagalanTidakMenghapusDataLama() = runTest {
        jawab(suhu = 30.0)
        repository.segarkan(paksa = false)

        server.enqueue(MockResponse().setResponseCode(400))
        try {
            repository.segarkan(paksa = true)
            fail("Seharusnya gagal")
        } catch (e: HttpException) {
            assertEquals(400, e.code())
        }
        assertEquals(listOf(30), suhuTersimpan())
    }
}
