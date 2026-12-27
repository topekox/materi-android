package id.belajarandroid.album

import androidx.room3.Database
import androidx.room3.RoomDatabase

@Database(entities = [Foto::class], version = 1)
abstract class FotoDatabase : RoomDatabase() {
    abstract fun fotoDao(): FotoDao
}
