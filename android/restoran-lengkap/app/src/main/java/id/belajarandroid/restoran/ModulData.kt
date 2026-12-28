package id.belajarandroid.restoran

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
    fun database(@ApplicationContext context: Context): RestoranDatabase =
        Room.databaseBuilder<RestoranDatabase>(context, "restoran.db")
            .setDriver(AndroidSQLiteDriver())
            .build()

    @Provides
    fun dao(database: RestoranDatabase): RestoranDao = database.dao()

    @Provides
    @Singleton
    fun layanan(): LayananRestoran = buatLayananRestoran(BuildConfig.ALAMAT_SERVER)

    @Provides
    @Singleton
    fun layananPetugas(sesi: Sesi): LayananPetugas =
        buatLayananPetugas(BuildConfig.ALAMAT_SERVER, sesi)
}
