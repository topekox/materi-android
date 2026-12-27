package id.belajarandroid.dompet

import android.app.Application
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver

class AplikasiDompet : Application() {
    /** Dibuat saat pertama kali dipakai, lalu dipakai bersama oleh seluruh aplikasi. */
    val database: DompetDatabase by lazy {
        Room.databaseBuilder<DompetDatabase>(this, "dompet.db")
            .setDriver(AndroidSQLiteDriver())
            .addMigrations(Migrasi2Ke3)
            .addCallback(IsiKategoriAwal)
            .build()
    }
}
