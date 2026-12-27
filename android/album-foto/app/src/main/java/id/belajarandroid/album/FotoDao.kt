package id.belajarandroid.album

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FotoDao {
    @Query("SELECT * FROM foto ORDER BY ditambahkan DESC, id")
    fun semua(): Flow<List<Foto>>

    @Query("SELECT id FROM foto")
    suspend fun semuaId(): List<String>

    @Insert
    suspend fun tambah(foto: Foto)

    @Query("UPDATE foto SET keterangan = :keterangan WHERE id = :id")
    suspend fun ubahKeterangan(id: String, keterangan: String)

    @Query("UPDATE foto SET favorit = NOT favorit WHERE id = :id")
    suspend fun ubahFavorit(id: String)

    @Query("DELETE FROM foto WHERE id = :id")
    suspend fun hapus(id: String)
}
