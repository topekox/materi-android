package id.belajarandroid.cuaca

import android.app.Application
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver

class AplikasiCuacaKota : Application() {
    /** Dibuat saat pertama kali dipakai, lalu dipakai bersama oleh seluruh aplikasi. */
    val repository: CuacaRepository by lazy {
        val database = Room.databaseBuilder<CuacaDatabase>(this, "cuaca.db")
            .setDriver(AndroidSQLiteDriver())
            .build()
        CuacaRepositoryTersimpan(
            layanan = buatLayananCuaca("https://api.open-meteo.com/"),
            dao = database.cuacaDao()
        )
    }
}
