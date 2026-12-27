package id.belajarandroid.dompet

import androidx.room3.Database
import androidx.room3.RoomDatabase

@Database(entities = [Pengeluaran::class], version = 1)
abstract class DompetDatabase : RoomDatabase() {
    abstract fun pengeluaranDao(): PengeluaranDao
}
