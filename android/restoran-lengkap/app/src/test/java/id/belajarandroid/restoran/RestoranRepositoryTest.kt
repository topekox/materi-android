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

class RestoranRepositoryTest {
    private val server = MockWebServer()
    private val dao = DaoPalsu()
    private lateinit var repository: RestoranRepository

    @Before
    fun siapkan() {
        server.start()
        repository = RestoranRepository(buatLayananRestoran(server.url("/").toString()), dao)
        dao.menu.value = contohMenu
        dao.item.value = listOf(ItemKeranjang(1, 2, "Tidak pedas"))
    }

    @After
    fun matikan() = server.shutdown()

    private fun jawab(kode: Int, isi: String) = server.enqueue(
        MockResponse().setResponseCode(kode).setHeader("Content-Type", "application/json").setBody(isi)
    )

    private fun putus() =
        server.enqueue(MockResponse().setSocketPolicy(SocketPolicy.DISCONNECT_AFTER_REQUEST))

    private fun dikirim(): PesananBaru =
        jsonRestoran.decodeFromString(server.takeRequest().body.readUtf8())

    @Test
    fun pesananBerhasilMengosongkanKeranjang() = runBlocking {
        jawab(201, jsonRestoran.encodeToString(contohPesanan))

        assertEquals(Hasil.Berhasil(contohPesanan), repository.pesan(meja = 5))
        assertEquals(listOf(ItemBaru(1, 2, "Tidak pedas")), dikirim().item)
        assertEquals(emptyList<ItemKeranjang>(), dao.item.value)
        assertEquals(listOf(contohPesanan), dao.pesanan.value)
        assertNull(dao.kiriman.value)
    }

    @Test
    fun setelahTerputusPesananDikirimDenganIdYangSama() = runBlocking {
        putus()
        assertEquals(Hasil.TidakPasti, repository.pesan(meja = 5))

        // Keranjang terkunci: perubahan diabaikan sampai nasib pesanannya jelas.
        repository.ubahJumlah(1, 1)
        assertEquals(2, dao.item.value.single().jumlah)

        jawab(201, jsonRestoran.encodeToString(contohPesanan))
        repository.pesan(meja = 9)
        assertEquals(dikirim(), dikirim())
        assertNull(dao.kiriman.value)
    }

    @Test
    fun pesananDitolakMembukaKeranjangLagi() = runBlocking {
        jawab(409, """{"pesan":"Es Teh sudah habis"}""")

        assertEquals(Hasil.Ditolak(409, "Es Teh sudah habis"), repository.pesan(meja = 5))
        assertNull(dao.kiriman.value)
        repository.ubahJumlah(1, 1)
        assertEquals(3, dao.item.value.single().jumlah)
    }

    @Test
    fun menuLamaTetapAdaSaatServerMati() = runBlocking {
        putus()

        assertEquals(Hasil.TidakPasti, repository.segarkanMenu())
        assertEquals(contohMenu, dao.menu.value)
    }

    @Test
    fun menuBaruMenggantikanYangLama() = runBlocking {
        jawab(200, jsonRestoran.encodeToString(contohMenu.drop(1)))

        repository.segarkanMenu()
        assertEquals(contohMenu.drop(1), dao.menu.value)
        assertEquals(emptyList<ItemKeranjang>(), dao.item.value)
    }

    @Test
    fun menuYangSedangDikirimTidakIkutHilang() = runBlocking {
        putus()
        repository.pesan(meja = 5)
        jawab(200, jsonRestoran.encodeToString(contohMenu.drop(1)))

        repository.segarkanMenu()
        assertEquals(1, dao.item.value.single().menuId)
    }

    @Test
    fun saringMenurutKategoriDanNama() {
        assertEquals(listOf(1, 2), saring(contohMenu, "Makanan", "").map { it.id })
        assertEquals(listOf(1, 2, 8), saring(contohMenu, null, " goreng ").map { it.id })
        assertEquals(emptyList<Int>(), saring(contohMenu, "Minuman", "goreng").map { it.id })
    }
}
