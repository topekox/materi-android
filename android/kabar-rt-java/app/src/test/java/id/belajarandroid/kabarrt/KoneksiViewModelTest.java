package id.belajarandroid.kabarrt;

import static org.junit.Assert.assertEquals;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import org.junit.Rule;
import org.junit.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import id.belajarandroid.kabarrt.KoneksiViewModel.Keadaan;

public class KoneksiViewModelTest {

    @Rule
    public final InstantTaskExecutorRule aturan = new InstantTaskExecutorRule();

    /** Permintaan yang ditahan, supaya test bisa memilih kapan server menjawab. */
    private final List<Selesai> permintaan = new ArrayList<>();
    private final KoneksiViewModel viewModel = new KoneksiViewModel(permintaan::add);

    @Test
    public void berhasilMenjadiTerhubung() {
        viewModel.periksa();
        assertEquals(Keadaan.MEMERIKSA, viewModel.keadaan().getValue());

        permintaan.get(0).kabari(null);

        assertEquals(Keadaan.TERHUBUNG, viewModel.keadaan().getValue());
    }

    @Test
    public void gagalLaluBisaDicobaLagi() {
        viewModel.periksa();
        permintaan.get(0).kabari(new IOException("putus"));
        assertEquals(Keadaan.GAGAL, viewModel.keadaan().getValue());

        viewModel.periksa();

        assertEquals(Keadaan.MEMERIKSA, viewModel.keadaan().getValue());
    }

    @Test
    public void ketukanKeduaTidakMengirimPermintaanBaru() {
        viewModel.periksa();
        viewModel.periksa();

        assertEquals(1, permintaan.size());
    }
}
