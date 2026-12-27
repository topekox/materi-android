package id.belajarandroid.restoran

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class RestoranTest {
    private val restoran = Restoran(daftarMenu, sekarang = { 1_000 })

    private fun pesan(permintaan: String = "permintaan-1", meja: Int = 5) = restoran.pesan(
        PesananBaru(permintaan, meja, listOf(ItemBaru(1, 2, "tidak pedas"), ItemBaru(5, 1)))
    )

    private fun hidangkan(id: String) {
        restoran.ubahStatus(id, Status.DIMASAK, Peran.DAPUR)
        restoran.ubahStatus(id, Status.SIAP, Peran.DAPUR)
        restoran.ubahStatus(id, Status.DIHIDANGKAN, Peran.KASIR)
    }

    @Test
    fun totalDihitungDariHargaMenu() {
        assertEquals(56_000, pesan().total)
    }

    @Test
    fun permintaanYangSamaTidakMenjadiDuaPesanan() {
        assertEquals(pesan().id, pesan().id)
        assertEquals(1, restoran.denganStatus(setOf(Status.BARU)).size)
    }

    @Test
    fun menuHabisDitolak() {
        restoran.ubahMenu(5, tersedia = false)

        val galat = assertThrows(Bentrok::class.java) { pesan() }
        assertEquals("Es Teh sudah habis", galat.message)
    }

    @Test
    fun isianYangSalahDitolak() {
        assertThrows(DataSalah::class.java) { pesan(meja = 21) }
        assertThrows(DataSalah::class.java) {
            restoran.pesan(PesananBaru("permintaan-2", 1, listOf(ItemBaru(1, -3))))
        }
        assertThrows(DataSalah::class.java) {
            restoran.pesan(PesananBaru("permintaan-3", 1, emptyList()))
        }
    }

    @Test
    fun statusTidakBisaMelompat() {
        val id = pesan().id

        assertThrows(Bentrok::class.java) { restoran.ubahStatus(id, Status.SIAP, Peran.DAPUR) }
        assertThrows(DataSalah::class.java) { restoran.ubahStatus(id, Status.LUNAS, Peran.KASIR) }
        assertThrows(TidakBerhak::class.java) { restoran.ubahStatus(id, Status.DIMASAK, Peran.KASIR) }
    }

    @Test
    fun hanyaPesananBaruYangBisaDibatalkan() {
        assertEquals(Status.DIBATALKAN, restoran.batalkan(pesan().id).status)

        val dimasak = pesan("permintaan-2").id
        restoran.ubahStatus(dimasak, Status.DIMASAK, Peran.DAPUR)
        assertThrows(Bentrok::class.java) { restoran.batalkan(dimasak) }
    }

    @Test
    fun satuMejaBisaMembayarBeberapaPesanan() {
        val id = listOf(pesan("permintaan-1").id, pesan("permintaan-2").id)
        id.forEach(::hidangkan)

        assertThrows(DataSalah::class.java) { restoran.bayar(Pembayaran(5, id, 100_000)) }
        assertEquals(Struk(5, 112_000, 150_000, 38_000), restoran.bayar(Pembayaran(5, id, 150_000)))
        assertThrows(Bentrok::class.java) { restoran.bayar(Pembayaran(5, id, 150_000)) }
    }
}
