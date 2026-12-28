package id.belajarandroid.gempa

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
    fun database(@ApplicationContext context: Context): GempaDatabase =
        Room.databaseBuilder<GempaDatabase>(context, "gempa.db")
            .setDriver(AndroidSQLiteDriver())
            .build()

    @Provides
    fun dao(database: GempaDatabase): GempaDao = database.dao()

    @Provides
    @Singleton
    fun layanan(): LayananBmkg = buatLayananBmkg("https://www.bmkg.go.id/")
}
