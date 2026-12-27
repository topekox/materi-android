package id.belajarandroid.album

import android.content.Context
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import coil3.ImageLoader
import coil3.SingletonImageLoader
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
    fun database(@ApplicationContext context: Context): FotoDatabase =
        Room.databaseBuilder<FotoDatabase>(context, "album.db")
            .setDriver(AndroidSQLiteDriver())
            .build()
}

@Module
@InstallIn(SingletonComponent::class)
object ModulData {
    @Provides
    fun fotoDao(database: FotoDatabase): FotoDao = database.fotoDao()

    @Provides
    fun jam(): Jam = Jam { System.currentTimeMillis() }

    /** Pembaca gambar yang sama dengan yang dipakai AsyncImage di layar. */
    @Provides
    fun pembacaGambar(@ApplicationContext context: Context): ImageLoader =
        SingletonImageLoader.get(context)

    /** Hidup selama aplikasi hidup, tidak berhenti saat sebuah layar ditutup. */
    @Provides
    @Singleton
    fun lingkupAplikasi(): CoroutineScope = MainScope()
}

@Module
@InstallIn(SingletonComponent::class)
interface ModulAntarmuka {
    @Binds
    fun repository(lokal: AlbumRepositoryLokal): AlbumRepository

    @Binds
    fun berkas(lokal: BerkasFotoLokal): BerkasFoto
}
