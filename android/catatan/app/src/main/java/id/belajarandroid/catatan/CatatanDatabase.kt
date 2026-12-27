package id.belajarandroid.catatan

import androidx.room3.Database
import androidx.room3.RoomDatabase

@Database(entities = [Catatan::class], version = 1)
abstract class CatatanDatabase : RoomDatabase() {
    abstract fun catatanDao(): CatatanDao
}
