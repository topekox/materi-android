package id.belajarandroid.kebun;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.room.Room;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import javax.inject.Singleton;

import dagger.Module;
import dagger.Provides;
import dagger.hilt.InstallIn;
import dagger.hilt.android.qualifiers.ApplicationContext;
import dagger.hilt.components.SingletonComponent;

@Module
@InstallIn(SingletonComponent.class)
public class KebunModule {

    @Provides
    @Singleton
    static KebunApi api() {
        return KlienKebun.buat(KlienKebun.ALAMAT);
    }

    @Provides
    @Singleton
    static KebunDatabase database(@ApplicationContext Context context) {
        return Room.databaseBuilder(context, KebunDatabase.class, "kebun.db").build();
    }

    @Provides
    static TanamanDao tanamanDao(KebunDatabase database) {
        return database.tanamanDao();
    }

    @Provides
    static SharedPreferences catatan(@ApplicationContext Context context) {
        return context.getSharedPreferences("kebun", Context.MODE_PRIVATE);
    }

    @Provides
    @Singleton
    static Executor latarBelakang() {
        return Executors.newSingleThreadExecutor();
    }
}
