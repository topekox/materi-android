package id.belajarandroid.gempa

import java.util.TimeZone
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class DaoPalsu : GempaDao {
    val gempa = MutableStateFlow(emptyList<Gempa>())
    val pembaruan = MutableStateFlow(emptyList<Pembaruan>())

    override fun gempa(jenis: Jenis): Flow<List<Gempa>> = gempa.map { g -> g.filter { it.jenis == jenis } }
    override fun pembaruan(jenis: Jenis): Flow<Pembaruan?> = pembaruan.map { p -> p.find { it.jenis == jenis } }
    override suspend fun hapus(jenis: Jenis) { gempa.value = gempa.value.filter { it.jenis != jenis } }
    override suspend fun simpan(gempa: List<Gempa>) { this.gempa.value += gempa }
    override suspend fun simpan(pembaruan: Pembaruan) {
        this.pembaruan.value = this.pembaruan.value.filter { it.jenis != pembaruan.jenis } + pembaruan
    }
}

class GempaTest {
    private val server = MockWebServer()
    private val dao = DaoPalsu()
    private lateinit var repository: GempaRepository

    private val bmkg = GempaBmkg(
        waktu = "2026-12-27T04:03:09+00:00",
        koordinat = "-3.12,127.17",
        magnitudo = "5.2",
        kedalaman = "10 km",
        wilayah = "17 km TimurLaut BURU-MALUKU",
        potensi = "Tidak berpotensi tsunami"
    )

    @Before
    fun siapkan() {
        server.start()
        repository = GempaRepository(buatLayananBmkg(server.url("/").toString()), dao)
    }

    @After
    fun matikan() = server.shutdown()

    private fun jawab(kode: Int, isi: String) = server.enqueue(MockResponse().setResponseCode(kode).setBody(isi))

    @Test
    fun teksDariBmkgMenjadiAngka() {
        val gempa = bmkg.keGempa(Jenis.BESAR)!!

        assertEquals(-3.12, gempa.lintang, 0.0)
        assertEquals(127.17, gempa.bujur, 0.0)
        assertEquals(5.2, gempa.magnitudo, 0.0)
        assertEquals(10, gempa.kedalaman)
        assertEquals("27 Des 2026, 11.03 WIB", teksWaktu(gempa.waktu, TimeZone.getTimeZone("Asia/Jakarta")))
        assertNull(gempa.dirasakan)
    }

    @Test
    fun dataRusakDilewati() {
        assertNull(bmkg.copy(koordinat = "").keGempa(Jenis.BESAR))
        assertNull(bmkg.copy(koordinat = "127.17,-3.12").keGempa(Jenis.BESAR))
        assertNull(bmkg.copy(magnitudo = "-").keGempa(Jenis.BESAR))
        assertNull(bmkg.copy(waktu = "kemarin").keGempa(Jenis.BESAR))
    }

    @Test
    fun jawabanBmkgDisimpan() = runBlocking {
        jawab(
            200,
            """{"Infogempa":{"gempa":[
                {"Tanggal":"28 Des 2026","DateTime":"2026-12-27T20:48:32+00:00","Coordinates":"-6.72,107.37",
                 "Magnitude":"3.2","Kedalaman":"5 km","Wilayah":"Purwakarta","Dirasakan":"II - III Plered"},
                {"DateTime":"","Coordinates":"","Magnitude":"","Kedalaman":"","Wilayah":""}]}}"""
        )

        assertEquals(Hasil.Berhasil, repository.segarkan(Jenis.DIRASAKAN))
        assertEquals("/publik/gempa/dirasakan", server.takeRequest().path)
        assertEquals("II - III Plered", dao.gempa.value.single().dirasakan)
        assertNotNull(dao.pembaruan.value.single())
    }

    @Test
    fun dataLamaTetapAdaSaatGagal() = runBlocking {
        dao.gempa.value = contohGempa
        jawab(503, "")
        jawab(200, """{"Infogempa":{"gempa":[]}}""")
        jawab(200, "<html>")

        repeat(3) { assertTrue(repository.segarkan(Jenis.BESAR) is Hasil.Gagal) }
        assertEquals(contohGempa, dao.gempa.value)
    }

    @Test
    fun batasGolonganKedalaman() {
        assertEquals(Golongan.DANGKAL, golongan(59))
        assertEquals(Golongan.MENENGAH, golongan(60))
        assertEquals(Golongan.MENENGAH, golongan(300))
        assertEquals(Golongan.DALAM, golongan(301))
        assertEquals("5,0", teksMagnitudo(5.0))
    }
}
