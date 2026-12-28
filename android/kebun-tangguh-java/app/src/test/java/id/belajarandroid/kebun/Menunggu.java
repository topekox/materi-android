package id.belajarandroid.kebun;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;

final class Menunggu {

    private Menunggu() {
    }

    /** Menunggu sampai LiveData berisi nilai yang cocok, paling lama 5 detik. */
    static <T> T sampai(LiveData<T> data, Predicate<T> cocok) throws InterruptedException {
        CountDownLatch pintu = new CountDownLatch(1);
        Observer<T> pengamat = nilai -> {
            if (cocok.test(nilai)) {
                pintu.countDown();
            }
        };
        data.observeForever(pengamat);
        boolean dapat = pintu.await(5, TimeUnit.SECONDS);
        data.removeObserver(pengamat);
        if (!dapat) {
            throw new AssertionError("Nilai yang ditunggu tidak datang: " + data.getValue());
        }
        return data.getValue();
    }
}
