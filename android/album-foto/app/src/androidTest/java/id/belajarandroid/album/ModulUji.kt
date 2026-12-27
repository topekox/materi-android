package id.belajarandroid.album

import android.content.Context
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import dagger.Module
import dagger.Provides
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import javax.inject.Singleton

/** Pengganti ModulDatabase: foto asli di HP tidak tersentuh. */
@Module
@TestInstallIn(components = [SingletonComponent::class], replaces = [ModulDatabase::class])
object ModulUji {
    @Provides
    @Singleton
    fun database(@ApplicationContext context: Context): FotoDatabase =
        Room.inMemoryDatabaseBuilder<FotoDatabase>(context)
            .setDriver(AndroidSQLiteDriver())
            .build()
}
