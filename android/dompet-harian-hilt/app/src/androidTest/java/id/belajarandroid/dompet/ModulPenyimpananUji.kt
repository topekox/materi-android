package id.belajarandroid.dompet

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import dagger.Module
import dagger.Provides
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import java.io.File
import javax.inject.Singleton

/** Pengganti ModulPenyimpanan: data asli di HP tidak tersentuh. */
@Module
@TestInstallIn(components = [SingletonComponent::class], replaces = [ModulPenyimpanan::class])
object ModulPenyimpananUji {
    @Provides
    @Singleton
    fun database(@ApplicationContext context: Context): DompetDatabase =
        Room.inMemoryDatabaseBuilder<DompetDatabase>(context)
            .setDriver(AndroidSQLiteDriver())
            .addCallback(IsiKategoriAwal)
            .build()

    @Provides
    @Singleton
    fun dataStore(@ApplicationContext context: Context): DataStore<Preferences> =
        PreferenceDataStoreFactory.create {
            File.createTempFile("uji", ".preferences_pb", context.cacheDir).also { it.delete() }
        }
}
