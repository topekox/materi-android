package id.belajarandroid.stokwarung;

import android.content.Context;
import android.content.SharedPreferences;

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
public abstract class StokModule {

    @Binds
    abstract StokRepository repository(StokRepositoryLokal asli);

    @Provides
    @Singleton
    static StokDatabase database(@ApplicationContext Context context) {
        return Room.databaseBuilder(context, StokDatabase.class, "stok-room.db")
                .addMigrations(Migrasi.SATU_KE_DUA)
                .build();
    }

    @Provides
    static BarangDao barangDao(StokDatabase database) {
        return database.barangDao();
    }

    @Provides
    static SharedPreferences pengaturan(@ApplicationContext Context context) {
        return context.getSharedPreferences("pengaturan", Context.MODE_PRIVATE);
    }

    /** Satu thread, jadi perubahan dikerjakan sesuai urutan ketukan. */
    @Provides
    @Singleton
    static ExecutorService executor() {
        return Executors.newSingleThreadExecutor();
    }
}
