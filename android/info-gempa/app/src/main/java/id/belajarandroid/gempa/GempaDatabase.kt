package id.belajarandroid.gempa

import androidx.room3.Dao
import androidx.room3.Database
import androidx.room3.Query
import androidx.room3.RoomDatabase
import androidx.room3.Transaction
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface GempaDao {
    @Query("SELECT * FROM gempa WHERE jenis = :jenis ORDER BY waktu DESC")
    fun gempa(jenis: Jenis): Flow<List<Gempa>>

    @Query("SELECT * FROM pembaruan WHERE jenis = :jenis")
    fun pembaruan(jenis: Jenis): Flow<Pembaruan?>

    @Query("DELETE FROM gempa WHERE jenis = :jenis")
    suspend fun hapus(jenis: Jenis)

    @Upsert
    suspend fun simpan(gempa: List<Gempa>)

    @Upsert
    suspend fun simpan(pembaruan: Pembaruan)

    @Transaction
    suspend fun ganti(gempa: List<Gempa>, pembaruan: Pembaruan) {
        hapus(pembaruan.jenis)
        simpan(gempa)
        simpan(pembaruan)
    }
}

@Database(entities = [Gempa::class, Pembaruan::class], version = 1)
abstract class GempaDatabase : RoomDatabase() {
    abstract fun dao(): GempaDao
}
