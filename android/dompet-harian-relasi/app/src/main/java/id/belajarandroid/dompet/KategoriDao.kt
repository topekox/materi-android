package id.belajarandroid.dompet

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface KategoriDao {
    @Query(
        """
        SELECT kategori.id, kategori.nama, COALESCE(SUM(pengeluaran.jumlah), 0) AS total
        FROM kategori
        LEFT JOIN pengeluaran ON pengeluaran.kategoriId = kategori.id
        GROUP BY kategori.id
        ORDER BY kategori.id
        """
    )
    fun denganTotal(): Flow<List<KategoriDenganTotal>>

    @Insert
    suspend fun tambah(kategori: Kategori): Long

    @Delete
    suspend fun hapus(kategori: Kategori)
}
