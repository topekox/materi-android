package id.belajarandroid.restoran

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface RestoranDao {
    @Query("SELECT * FROM menu ORDER BY id")
    fun menu(): Flow<List<Menu>>

    @Upsert
    suspend fun simpanMenu(menu: List<Menu>)

    @Query("DELETE FROM menu WHERE id NOT IN (:id)")
    suspend fun hapusMenuSelain(id: List<Int>)

    @Query("DELETE FROM keranjang WHERE menuId NOT IN (SELECT id FROM menu)")
    suspend fun hapusItemTanpaMenu()

    @Transaction
    suspend fun gantiMenu(baru: List<Menu>) {
        simpanMenu(baru)
        // Isi keranjang yang sedang dikirim tidak boleh ikut hilang.
        if (pengiriman() != null) return
        hapusMenuSelain(baru.map { it.id })
        hapusItemTanpaMenu()
    }

    @Query("SELECT * FROM keranjang ORDER BY menuId")
    fun keranjang(): Flow<List<ItemKeranjang>>

    @Query("SELECT * FROM keranjang WHERE menuId = :menuId")
    suspend fun item(menuId: Int): ItemKeranjang?

    @Upsert
    suspend fun simpanItem(item: ItemKeranjang)

    @Query("DELETE FROM keranjang WHERE menuId = :menuId")
    suspend fun hapusItem(menuId: Int)

    @Query("DELETE FROM keranjang")
    suspend fun kosongkanKeranjang()

    @Transaction
    suspend fun ubahJumlah(menuId: Int, selisih: Int) {
        if (pengiriman() != null) return
        val lama = item(menuId) ?: ItemKeranjang(menuId, jumlah = 0)
        val jumlah = (lama.jumlah + selisih).coerceAtMost(JUMLAH_MAKSIMAL)
        if (jumlah <= 0) hapusItem(menuId) else simpanItem(lama.copy(jumlah = jumlah))
    }

    @Transaction
    suspend fun ubahCatatan(menuId: Int, catatan: String) {
        if (pengiriman() != null) return
        item(menuId)?.let { simpanItem(it.copy(catatan = catatan)) }
    }

    @Query("SELECT * FROM pengiriman")
    fun aliranPengiriman(): Flow<Pengiriman?>

    @Query("SELECT * FROM pengiriman")
    suspend fun pengiriman(): Pengiriman?

    @Upsert
    suspend fun simpanPengiriman(pengiriman: Pengiriman)

    @Query("DELETE FROM pengiriman")
    suspend fun hapusPengiriman()

    @Query("SELECT * FROM pesanan ORDER BY dibuat DESC")
    fun semuaPesanan(): Flow<List<Pesanan>>

    @Query("SELECT * FROM pesanan WHERE id = :id")
    fun pesanan(id: String): Flow<Pesanan?>

    @Upsert
    suspend fun simpanPesanan(pesanan: Pesanan)

    @Query("DELETE FROM pesanan WHERE id = :id")
    suspend fun hapusPesanan(id: String)

    /** Ketiganya berhasil bersama, atau tidak sama sekali. */
    @Transaction
    suspend fun selesaiMemesan(pesanan: Pesanan) {
        simpanPesanan(pesanan)
        kosongkanKeranjang()
        hapusPengiriman()
    }
}
