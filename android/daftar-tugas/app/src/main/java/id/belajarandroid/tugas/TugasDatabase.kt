package id.belajarandroid.tugas

import androidx.room3.Database
import androidx.room3.RoomDatabase

@Database(entities = [Tugas::class], version = 1)
abstract class TugasDatabase : RoomDatabase() {
    abstract fun tugasDao(): TugasDao
}
