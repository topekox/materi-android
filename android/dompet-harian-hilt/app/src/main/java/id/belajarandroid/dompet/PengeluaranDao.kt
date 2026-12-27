package id.belajarandroid.dompet

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface PengeluaranDao {
    /** [kategoriId] null berarti semua kategori. */
    @Transaction
    @Query(
        """
        SELECT * FROM pengeluaran
        WHERE nama LIKE '%' || :kata || '%'
          AND (:kategoriId IS NULL OR kategoriId = :kategoriId)
        ORDER BY waktu DESC, id DESC
        """
    )
    fun cari(kata: String, kategoriId: Int?): Flow<List<PengeluaranLengkap>>

    @Query("SELECT COALESCE(SUM(jumlah), 0) FROM pengeluaran WHERE waktu >= :sejak")
    fun totalSejak(sejak: Long): Flow<Long>

    /** Menambah kalau id-nya belum ada, mengubah kalau sudah ada. */
    @Upsert
    suspend fun simpan(pengeluaran: Pengeluaran)

    @Delete
    suspend fun hapus(pengeluaran: Pengeluaran)
}
