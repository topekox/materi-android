package id.belajarandroid.hitungprima;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.lifecycle.SavedStateHandle;

import org.junit.Rule;
import org.junit.Test;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.IntConsumer;

import id.belajarandroid.hitungprima.KeadaanHitung.Status;

public class HitungViewModelTest {

    /** Di unit test tidak ada main thread Android, jadi LiveData dijalankan langsung. */
    @Rule
    public final InstantTaskExecutorRule langsung = new InstantTaskExecutorRule();

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final PenghitungPalsu penghitung = new PenghitungPalsu();
    private final SavedStateHandle simpanan = new SavedStateHandle();

    @Test
    public void hasilnyaSampaiKeLayar() throws InterruptedException {
        HitungViewModel viewModel = new HitungViewModel(simpanan, penghitung, executor);
        assertEquals(Status.SIAP, viewModel.keadaan().getValue().status());

        viewModel.mulai(100);
        tungguSelesai();

        assertEquals(Status.SELESAI, viewModel.keadaan().getValue().status());
        assertEquals(7, viewModel.keadaan().getValue().jumlah());
    }

    @Test
    public void pembatalanTidakTertimpaHasil() throws InterruptedException {
        HitungViewModel viewModel = new HitungViewModel(simpanan, penghitung, executor);

        penghitung.tungguDibatalkan = true;
        viewModel.mulai(100);
        viewModel.batalkan();
        tungguSelesai();

        assertEquals(Status.DIBATALKAN, viewModel.keadaan().getValue().status());
        assertFalse(simpanan.contains("batas"));
    }

    @Test
    public void permintaanTerakhirDiulang() throws InterruptedException {
        simpanan.set("batas", 10);

        HitungViewModel viewModel = new HitungViewModel(simpanan, penghitung, executor);
        tungguSelesai();

        assertEquals(10, penghitung.batasTerakhir);
        assertEquals(Status.SELESAI, viewModel.keadaan().getValue().status());
    }

    private void tungguSelesai() throws InterruptedException {
        executor.shutdown();
        assertTrue(executor.awaitTermination(10, TimeUnit.SECONDS));
    }

    /** Selalu menjawab 7, tanpa menghitung apa pun. */
    private static class PenghitungPalsu implements Penghitung {

        private volatile int batasTerakhir;
        private volatile boolean tungguDibatalkan;

        @Override
        public int hitung(int batas, IntConsumer saatMaju) throws InterruptedException {
            batasTerakhir = batas;
            if (tungguDibatalkan) {
                Thread.sleep(10_000);
            }
            return 7;
        }
    }
}
