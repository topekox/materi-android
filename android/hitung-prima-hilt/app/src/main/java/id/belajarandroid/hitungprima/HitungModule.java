package id.belajarandroid.hitungprima;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.inject.Singleton;

import dagger.Binds;
import dagger.Module;
import dagger.Provides;
import dagger.hilt.InstallIn;
import dagger.hilt.components.SingletonComponent;

@Module
@InstallIn(SingletonComponent.class)
public abstract class HitungModule {

    /** Kalau ada yang meminta Penghitung, berikan PenghitungPrima. */
    @Binds
    abstract Penghitung penghitung(PenghitungPrima asli);

    /** Class milik Java, jadi cara membuatnya ditulis sendiri. */
    @Provides
    @Singleton
    static ExecutorService executor() {
        return Executors.newFixedThreadPool(2);
    }
}
