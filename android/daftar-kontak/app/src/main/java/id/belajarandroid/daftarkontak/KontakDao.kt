package id.belajarandroid.daftarkontak

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Query
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface KontakDao {
    @Query("SELECT * FROM kontak ORDER BY nama COLLATE NOCASE, id")
    fun semua(): Flow<List<Kontak>>

    @Query("SELECT * FROM kontak WHERE id = :id")
    fun satu(id: Long): Flow<Kontak?>

    @Upsert
    suspend fun simpan(kontak: Kontak)

    @Delete
    suspend fun hapus(kontak: Kontak)
}
