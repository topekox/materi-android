package id.belajarandroid.catatan

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Query
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface CatatanDao {
    @Query(
        """
        SELECT * FROM catatan
        WHERE judul LIKE '%' || :kata || '%' OR isi LIKE '%' || :kata || '%'
        """
    )
    fun cari(kata: String): Flow<List<Catatan>>

    @Query("SELECT * FROM catatan WHERE id = :id")
    suspend fun ambil(id: String): Catatan?

    @Query("UPDATE catatan SET disematkan = NOT disematkan WHERE id = :id")
    suspend fun ubahSematan(id: String)

    @Upsert
    suspend fun simpan(catatan: Catatan)

    @Delete
    suspend fun hapus(catatan: Catatan)
}
