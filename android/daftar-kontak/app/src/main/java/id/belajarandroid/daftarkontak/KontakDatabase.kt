package id.belajarandroid.daftarkontak

import androidx.room3.Database
import androidx.room3.RoomDatabase

@Database(entities = [Kontak::class], version = 1)
abstract class KontakDatabase : RoomDatabase() {
    abstract fun kontakDao(): KontakDao
}
