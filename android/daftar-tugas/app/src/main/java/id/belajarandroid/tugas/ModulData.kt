package id.belajarandroid.tugas

import android.content.Context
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

/** Di test, modul ini diganti dengan database sementara. */
@Module
@InstallIn(SingletonComponent::class)
object ModulDatabase {
    @Provides
    @Singleton
    fun database(@ApplicationContext context: Context): TugasDatabase =
        Room.databaseBuilder<TugasDatabase>(context, "tugas.db")
            .setDriver(AndroidSQLiteDriver())
            .build()
}

@Module
@InstallIn(SingletonComponent::class)
object ModulData {
    @Provides
    fun tugasDao(database: TugasDatabase): TugasDao = database.tugasDao()

    @Provides
    fun jam(): Jam = Jam { System.currentTimeMillis() }

    /** Hidup selama aplikasi hidup, tidak berhenti saat sebuah layar ditutup. */
    @Provides
    @Singleton
    fun lingkupAplikasi(): CoroutineScope = MainScope()
}

@Module
@InstallIn(SingletonComponent::class)
interface ModulAntarmuka {
    @Binds
    fun repository(lokal: TugasRepositoryLokal): TugasRepository

    @Binds
    fun pengingat(alarm: PengingatAlarm): Pengingat
}
