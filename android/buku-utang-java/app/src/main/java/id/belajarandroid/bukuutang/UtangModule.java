package id.belajarandroid.bukuutang;

import android.content.Context;

import androidx.room.Room;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.inject.Singleton;

import dagger.Binds;
import dagger.Module;
import dagger.Provides;
import dagger.hilt.InstallIn;
import dagger.hilt.android.qualifiers.ApplicationContext;
import dagger.hilt.components.SingletonComponent;

@Module
@InstallIn(SingletonComponent.class)
public abstract class UtangModule {

    @Binds
    abstract UtangRepository repository(UtangRepositoryLokal asli);

    @Provides
    @Singleton
    static UtangDatabase database(@ApplicationContext Context context) {
        return Room.databaseBuilder(context, UtangDatabase.class, "utang.db").build();
    }

    @Provides
    static UtangDao dao(UtangDatabase database) {
        return database.dao();
    }

    /** Satu thread, jadi perubahan dikerjakan sesuai urutan ketukan. */
    @Provides
    @Singleton
    static ExecutorService executor() {
        return Executors.newSingleThreadExecutor();
    }
}
