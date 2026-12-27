package id.belajarandroid.restoran

import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first

class RestoranRepository @Inject constructor(
    private val layanan: LayananRestoran,
    private val dao: RestoranDao
) {
    val menu: Flow<List<Menu>> = dao.menu()
    val pengiriman: Flow<Pengiriman?> = dao.aliranPengiriman()
    val semuaPesanan: Flow<List<Pesanan>> = dao.semuaPesanan()

    val keranjang: Flow<List<IsiKeranjang>> = combine(dao.menu(), dao.keranjang()) { menu, item ->
        val menuById = menu.associateBy { it.id }
        item.mapNotNull { baris ->
            menuById[baris.menuId]?.let { IsiKeranjang(it, baris.jumlah, baris.catatan) }
        }
    }

    fun pesanan(id: String): Flow<Pesanan?> = dao.pesanan(id)

    suspend fun segarkanMenu(): Hasil<List<Menu>> = panggil { layanan.menu() }.also {
        if (it is Hasil.Berhasil) dao.gantiMenu(it.data)
    }

    suspend fun ubahJumlah(menuId: Int, selisih: Int) = dao.ubahJumlah(menuId, selisih)

    suspend fun ubahCatatan(menuId: Int, catatan: String) = dao.ubahCatatan(menuId, catatan.trim())

    suspend fun pesan(meja: Int): Hasil<Pesanan> {
        // Kalau pengiriman sebelumnya belum jelas nasibnya, ulangi dengan ID yang sama.
        val pengiriman = dao.pengiriman()
            ?: Pengiriman(UUID.randomUUID().toString(), meja).also { dao.simpanPengiriman(it) }
        val item = dao.keranjang().first().map { ItemBaru(it.menuId, it.jumlah, it.catatan) }

        val hasil = panggil {
            layanan.pesan(PesananBaru(pengiriman.idPermintaan, pengiriman.meja, item))
        }
        when (hasil) {
            is Hasil.Berhasil -> dao.selesaiMemesan(hasil.data)
            is Hasil.Ditolak -> dao.hapusPengiriman()
            Hasil.TidakPasti -> Unit
        }
        return hasil
    }

    suspend fun segarkanPesanan(id: String): Hasil<Pesanan> =
        simpan(id, panggil { layanan.pesanan(id) })

    suspend fun batalkan(id: String): Hasil<Pesanan> =
        simpan(id, panggil { layanan.batalkan(id) })

    private suspend fun simpan(id: String, hasil: Hasil<Pesanan>): Hasil<Pesanan> {
        when {
            hasil is Hasil.Berhasil -> dao.simpanPesanan(hasil.data)
            hasil is Hasil.Ditolak && hasil.kode == 404 -> dao.hapusPesanan(id)
        }
        return hasil
    }
}
