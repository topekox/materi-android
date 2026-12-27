package id.belajarandroid.catatan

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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.MainScope

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "catatan",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() }
)

/** Tempat data disimpan. Di test, modul ini diganti dengan yang sementara. */
@Module
@InstallIn(SingletonComponent::class)
object ModulPenyimpanan {
    @Provides
    @Singleton
    fun database(@ApplicationContext context: Context): CatatanDatabase =
        Room.databaseBuilder<CatatanDatabase>(context, "catatan.db")
            .setDriver(AndroidSQLiteDriver())
            .build()

    @Provides
    @Singleton
    fun dataStore(@ApplicationContext context: Context): DataStore<Preferences> = context.dataStore
}

@Module
@InstallIn(SingletonComponent::class)
object ModulData {
    @Provides
    fun catatanDao(database: CatatanDatabase): CatatanDao = database.catatanDao()

    @Provides
    fun jam(): Jam = Jam { System.currentTimeMillis() }

    /** Hidup selama aplikasi hidup, tidak berhenti saat sebuah layar ditutup. */
    @Provides
    @Singleton
    fun lingkupAplikasi(): CoroutineScope = MainScope()
}

@Module
@InstallIn(SingletonComponent::class)
interface ModulRepository {
    @Binds
    fun repository(lokal: CatatanRepositoryLokal): CatatanRepository
}
