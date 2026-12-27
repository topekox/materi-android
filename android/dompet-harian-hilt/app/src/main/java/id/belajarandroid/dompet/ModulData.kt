package id.belajarandroid.dompet

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStore
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "dompet",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() }
)

/** Tempat data disimpan. Di test, modul ini diganti dengan yang sementara. */
@Module
@InstallIn(SingletonComponent::class)
object ModulPenyimpanan {
    @Provides
    @Singleton
    fun database(@ApplicationContext context: Context): DompetDatabase =
        Room.databaseBuilder<DompetDatabase>(context, "dompet.db")
            .setDriver(AndroidSQLiteDriver())
            .addMigrations(Migrasi2Ke3)
            .addCallback(IsiKategoriAwal)
            .build()

    @Provides
    @Singleton
    fun dataStore(@ApplicationContext context: Context): DataStore<Preferences> = context.dataStore
}

/** Cara membuat bagian lainnya. */
@Module
@InstallIn(SingletonComponent::class)
object ModulData {
    @Provides
    fun pengeluaranDao(database: DompetDatabase): PengeluaranDao = database.pengeluaranDao()

    @Provides
    fun kategoriDao(database: DompetDatabase): KategoriDao = database.kategoriDao()

    @Provides
    fun jam(): Jam = Jam { System.currentTimeMillis() }
}

/** Kalau ada yang meminta DompetRepository, berikan DompetRepositoryLokal. */
@Module
@InstallIn(SingletonComponent::class)
interface ModulRepository {
    @Binds
    fun repository(lokal: DompetRepositoryLokal): DompetRepository
}
