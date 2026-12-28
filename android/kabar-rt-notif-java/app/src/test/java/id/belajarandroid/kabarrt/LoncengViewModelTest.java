package id.belajarandroid.kabarrt;

import static org.junit.Assert.assertEquals;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import org.junit.Rule;
import org.junit.Test;

public class LoncengViewModelTest {

    @Rule
    public final InstantTaskExecutorRule aturan = new InstantTaskExecutorRule();

    private final Palsu repository = new Palsu();
    private final LoncengViewModel viewModel = new LoncengViewModel(repository);

    @Test
    public void menyalaKalauDipilihDanDiizinkan() {
        viewModel.perbaruiIzin(true);
        assertEquals(false, viewModel.menyala().getValue());

        viewModel.ubah(true);

        assertEquals(true, viewModel.menyala().getValue());
        assertEquals(true, repository.dipilih);
    }

    @Test
    public void ikutMatiSaatIzinDicabutLaluPulihLagi() {
        viewModel.perbaruiIzin(true);
        viewModel.ubah(true);

        viewModel.perbaruiIzin(false);
        assertEquals(false, viewModel.menyala().getValue());

        viewModel.perbaruiIzin(true);
        assertEquals(true, viewModel.menyala().getValue());
    }

    private static class Palsu implements PengumumanRepository {

        boolean dipilih;

        @Override
        public boolean dipilih() {
            return dipilih;
        }

        @Override
        public void ubah(boolean dipilih) {
            this.dipilih = dipilih;
        }

        @Override
        public void sinkronkan() {
        }
    }
}
