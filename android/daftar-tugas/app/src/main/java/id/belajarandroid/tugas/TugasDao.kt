package id.belajarandroid.tugas

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Query
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface TugasDao {
    /** Yang punya tenggat lebih dulu, dari yang paling dekat. */
    @Query("SELECT * FROM tugas ORDER BY tenggat IS NULL, tenggat, id")
    fun semua(): Flow<List<Tugas>>

    @Query("SELECT * FROM tugas WHERE id = :id")
    suspend fun ambil(id: Long): Tugas?

    @Query("SELECT * FROM tugas WHERE tenggat IS NOT NULL AND NOT selesai AND NOT diingatkan")
    suspend fun perluDiingatkan(): List<Tugas>

    /** Hasilnya 1 kalau tugas ini memang waktunya diingatkan, atau 0 kalau tidak. */
    @Query(
        """
        UPDATE tugas SET diingatkan = 1
        WHERE id = :id AND tenggat <= :sekarang AND NOT selesai AND NOT diingatkan
        """
    )
    suspend fun tandaiDiingatkan(id: Long, sekarang: Long): Int

    /** Mengembalikan id baru kalau tugasnya ditambahkan. */
    @Upsert
    suspend fun simpan(tugas: Tugas): Long

    @Delete
    suspend fun hapus(tugas: Tugas)
}
