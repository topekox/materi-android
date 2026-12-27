package id.belajarandroid.dompet

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PengeluaranDao {
    @Query("SELECT * FROM pengeluaran ORDER BY waktu DESC, id DESC")
    fun semua(): Flow<List<Pengeluaran>>

    @Query("SELECT COALESCE(SUM(jumlah), 0) FROM pengeluaran")
    fun total(): Flow<Long>

    @Insert
    suspend fun tambah(pengeluaran: Pengeluaran)

    @Delete
    suspend fun hapus(pengeluaran: Pengeluaran)
}
