package id.belajarandroid.dompet

import kotlinx.coroutines.flow.Flow

/** Pemakaian bulan ini. [anggaran] 0 berarti belum diatur. */
data class Ringkasan(val terpakai: Long = 0, val anggaran: Long = 0) {
    val sisa: Long get() = anggaran - terpakai
}

/** Satu-satunya pintu ke data. Pemakainya tidak perlu tahu datanya disimpan di mana. */
interface DompetRepository {
    val kategori: Flow<List<KategoriDenganTotal>>
    val ringkasan: Flow<Ringkasan>

    /** [kategoriId] null berarti semua kategori. */
    fun cari(kata: String, kategoriId: Int?): Flow<List<PengeluaranLengkap>>

    suspend fun simpan(pengeluaran: Pengeluaran)
    suspend fun hapus(pengeluaran: Pengeluaran)
    suspend fun ubahAnggaran(jumlah: Long)
}
