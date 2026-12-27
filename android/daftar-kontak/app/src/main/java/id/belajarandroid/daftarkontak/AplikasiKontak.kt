package id.belajarandroid.daftarkontak

import android.app.Application
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver

class AplikasiKontak : Application() {
    val database: KontakDatabase by lazy {
        Room.databaseBuilder<KontakDatabase>(this, "kontak.db")
            .setDriver(AndroidSQLiteDriver())
            .build()
    }
}
