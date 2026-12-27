package id.belajarandroid.cuaca

import androidx.room3.ColumnTypeConverters
import androidx.room3.Dao
import androidx.room3.Database
import androidx.room3.Query
import androidx.room3.RoomDatabase
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface CuacaDao {
    @Query("SELECT * FROM cuaca ORDER BY id")
    fun semua(): Flow<List<Cuaca>>

    /** null berarti belum ada data sama sekali. */
    @Query("SELECT MIN(diambil) FROM cuaca")
    suspend fun palingLama(): Long?

    @Upsert
    suspend fun simpan(daftar: List<Cuaca>)
}

@Database(entities = [Cuaca::class], version = 1)
@ColumnTypeConverters(PengubahPerkiraan::class)
abstract class CuacaDatabase : RoomDatabase() {
    abstract fun cuacaDao(): CuacaDao
}
