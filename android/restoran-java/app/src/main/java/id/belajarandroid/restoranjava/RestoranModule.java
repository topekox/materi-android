package id.belajarandroid.restoranjava;

import android.content.Context;

import androidx.room.Room;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import javax.inject.Named;
import javax.inject.Singleton;

import dagger.Module;
import dagger.Provides;
import dagger.hilt.InstallIn;
import dagger.hilt.android.qualifiers.ApplicationContext;
import dagger.hilt.components.SingletonComponent;

@Module
@InstallIn(SingletonComponent.class)
public class RestoranModule {

    @Provides
    @Singleton
    static RestoranApi api() {
        return KlienRestoran.buat(KlienRestoran.ALAMAT);
    }

    @Provides
    @Singleton
    static RestoranDatabase database(@ApplicationContext Context context) {
        return Room.databaseBuilder(context, RestoranDatabase.class, "restoran.db").build();
    }

    @Provides
    static RestoranDao dao(RestoranDatabase database) {
        return database.dao();
    }

    /** Satu thread, supaya ketukan + dan - dikerjakan berurutan. */
    @Provides
    @Singleton
    @Named("data")
    static Executor data() {
        return Executors.newSingleThreadExecutor();
    }

    /** Terpisah, supaya server yang lambat tidak menahan ketukan di keranjang. */
    @Provides
    @Singleton
    @Named("jaringan")
    static Executor jaringan() {
        return Executors.newCachedThreadPool();
    }
}
