package id.belajarandroid.restoran

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/** Pengganti Room yang menyimpan semuanya di memori. */
class DaoPalsu : RestoranDao {
    val menu = MutableStateFlow(emptyList<Menu>())
    val item = MutableStateFlow(emptyList<ItemKeranjang>())
    val kiriman = MutableStateFlow<Pengiriman?>(null)
    val pesanan = MutableStateFlow(emptyList<Pesanan>())

    override fun menu(): Flow<List<Menu>> = menu
    override suspend fun simpanMenu(menu: List<Menu>) =
        this.menu.update { m -> (m.filter { lama -> menu.none { it.id == lama.id } } + menu).sortedBy { it.id } }
    override suspend fun hapusMenuSelain(id: List<Int>) = menu.update { m -> m.filter { it.id in id } }
    override suspend fun hapusItemTanpaMenu() =
        item.update { i -> i.filter { baris -> menu.value.any { it.id == baris.menuId } } }

    override fun keranjang(): Flow<List<ItemKeranjang>> = item
    override suspend fun item(menuId: Int) = item.value.find { it.menuId == menuId }
    override suspend fun simpanItem(item: ItemKeranjang) =
        this.item.update { i -> i.filter { it.menuId != item.menuId } + item }
    override suspend fun hapusItem(menuId: Int) = item.update { i -> i.filter { it.menuId != menuId } }
    override suspend fun kosongkanKeranjang() { item.value = emptyList() }

    override fun aliranPengiriman(): Flow<Pengiriman?> = kiriman
    override suspend fun pengiriman() = kiriman.value
    override suspend fun simpanPengiriman(pengiriman: Pengiriman) { kiriman.value = pengiriman }
    override suspend fun hapusPengiriman() { kiriman.value = null }

    override fun semuaPesanan(): Flow<List<Pesanan>> = pesanan
    override fun pesanan(id: String): Flow<Pesanan?> = pesanan.map { p -> p.find { it.id == id } }
    override suspend fun simpanPesanan(pesanan: Pesanan) =
        this.pesanan.update { p -> p.filter { it.id != pesanan.id } + pesanan }
    override suspend fun hapusPesanan(id: String) = pesanan.update { p -> p.filter { it.id != id } }
}
