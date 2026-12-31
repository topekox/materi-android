package id.belajarandroid.absensi

import android.content.Context
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ModulData {
    @Provides
    @Singleton
    fun database(@ApplicationContext context: Context): AbsensiDatabase =
        Room.databaseBuilder<AbsensiDatabase>(context, "absensi.db")
            .setDriver(AndroidSQLiteDriver())
            .build()

    @Provides
    fun dao(database: AbsensiDatabase): AbsensiDao = database.dao()
}
