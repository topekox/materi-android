package id.belajarandroid.restoran

import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.SocketPolicy
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class PetugasRepositoryTest {
    private val server = MockWebServer()
    private val sesi = Sesi()
    private lateinit var petugas: PetugasRepository

    private val dihidangkan = contohPesanan.copy(status = Status.DIHIDANGKAN)
    private val tagihan = Tagihan(meja = 5, pesanan = listOf(dihidangkan), belumDihidangkan = 0)

    @Before
    fun siapkan() {
        server.start()
        petugas = PetugasRepository(buatLayananPetugas("http://127.0.0.1:${server.port}/", sesi), sesi)
    }

    @After
    fun matikan() = server.shutdown()

    private fun jawab(kode: Int, isi: String) = server.enqueue(
        MockResponse().setResponseCode(kode).setHeader("Content-Type", "application/json").setBody(isi)
    )

    private fun putus() =
        server.enqueue(MockResponse().setSocketPolicy(SocketPolicy.DISCONNECT_AFTER_REQUEST))

    @Test
    fun tokenDikirimSetelahMasuk() = runBlocking {
        jawab(200, """{"token":"abc","peran":"DAPUR"}""")
        jawab(200, "[]")

        petugas.masuk("123456")
        petugas.pesanan(Status.BARU, Status.DIMASAK)

        assertEquals(Peran.DAPUR, sesi.keadaan.value.petugas?.peran)
        assertNull(server.takeRequest().getHeader("Authorization"))
        val kedua = server.takeRequest()
        assertEquals("Bearer abc", kedua.getHeader("Authorization"))
        assertEquals("BARU,DIMASAK", kedua.requestUrl?.queryParameter("status"))
    }

    @Test
    fun pinSalahTidakMemulaiSesi() = runBlocking {
        jawab(403, """{"pesan":"PIN salah"}""")

        assertEquals("PIN salah", petugas.masuk("000000").masalah())
        assertEquals(KeadaanSesi(), sesi.keadaan.value)
    }

    @Test
    fun tokenDitolakMengakhiriSesi() = runBlocking {
        sesi.mulai(HasilMasuk("lama", Peran.KASIR))
        jawab(401, """{"pesan":"Masuk dengan PIN dulu"}""")

        petugas.pesanan(Status.SIAP)
        assertEquals(KeadaanSesi(habis = true), sesi.keadaan.value)
    }

    @Test
    fun koneksiPutusTidakMengakhiriSesi() = runBlocking {
        val kasir = HasilMasuk("abc", Peran.KASIR)
        sesi.mulai(kasir)
        putus()

        assertEquals(Hasil.TidakPasti, petugas.pesanan(Status.SIAP))
        assertEquals(kasir, sesi.keadaan.value.petugas)
    }

    @Test
    fun pembayaranYangJawabannyaHilangBisaDiperiksa() = runBlocking {
        putus()
        assertEquals(Hasil.TidakPasti, petugas.bayar(tagihan, 100_000))

        jawab(200, "[]")
        assertEquals(Hasil.Berhasil(false), petugas.sudahLunas(tagihan))

        jawab(200, jsonRestoran.encodeToString(listOf(dihidangkan.copy(status = Status.LUNAS))))
        assertEquals(Hasil.Berhasil(true), petugas.sudahLunas(tagihan))
    }

    @Test
    fun pembayaranTidakDikirimDuaKaliDiamDiam() = runBlocking {
        // Permintaan pertama membuat sambungan yang dipakai lagi oleh pembayaran.
        jawab(200, "[]")
        petugas.pesanan(Status.DIHIDANGKAN)
        putus()
        jawab(409, """{"pesan":"Ada pesanan yang belum dihidangkan atau sudah lunas"}""")

        assertEquals(Hasil.TidakPasti, petugas.bayar(tagihan, 100_000))
        assertEquals(2, server.requestCount)
    }

    @Test
    fun tagihanDikelompokkanMenurutMeja() {
        val hasil = susunTagihan(
            listOf(
                dihidangkan,
                dihidangkan.copy(id = "b"),
                contohPesanan.copy(id = "c", status = Status.SIAP),
                dihidangkan.copy(id = "d", meja = 2),
                contohPesanan.copy(id = "e", meja = 9, status = Status.BARU)
            )
        )

        assertEquals(listOf(2, 5), hasil.map { it.meja })
        assertEquals(112_000L, hasil[1].total)
        assertEquals(1, hasil[1].belumDihidangkan)
    }

    @Test
    fun pilihanUangDibulatkanKeAtas() {
        assertEquals(listOf(56_000L, 100_000L), pilihanUang(56_000))
        assertEquals(listOf(31_000L, 50_000L, 100_000L), pilihanUang(31_000))
        assertEquals(listOf(100_000L), pilihanUang(100_000))
    }
}
