package id.belajarandroid.kabarrt;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import com.google.firebase.database.DatabaseException;

import org.junit.Rule;
import org.junit.Test;

import java.io.IOException;
import java.util.List;

public class KabarViewModelTest {

    @Rule
    public final InstantTaskExecutorRule aturan = new InstantTaskExecutorRule();

    private final KabarRepositoryPalsu repository = new KabarRepositoryPalsu();
    private final FotoRepositoryPalsu foto = new FotoRepositoryPalsu();
    private final KabarViewModel viewModel =
            new KabarViewModel(new AkunRepositoryPalsu(), repository, foto);

    @Test
    public void cobaLagiMembacaDariAwal() {
        viewModel.keadaan().observeForever(keadaan -> { });
        int sebelumnya = repository.dibaca;

        viewModel.cobaLagi();

        assertEquals(sebelumnya + 1, repository.dibaca);
    }

    @Test
    public void gagalMenghapusDiberitahukanSekali() {
        viewModel.hapus(new Kabar("k1", "uid-ani", "Ani", "Judul", "Isi", 0, false));
        repository.jawab(new DatabaseException("Permission denied"));

        assertEquals(List.of("hapus k1"), repository.permintaan);
        assertEquals(R.string.gagal_hapus, (int) viewModel.info().getValue());

        viewModel.infoSudahTampil();
        assertNull(viewModel.info().getValue());
    }

    @Test
    public void kabarTetapAdaKalauFotonyaGagalDihapus() {
        viewModel.hapus(new Kabar("k1", "uid-ani", "Ani", "Judul", "Isi", 0, true));
        foto.jawab(new IOException("putus"));

        assertEquals(List.of("hapus uid-ani/k1"), foto.permintaan);
        assertEquals(List.of(), repository.permintaan);
        assertEquals(R.string.gagal_hapus, (int) viewModel.info().getValue());
    }

    @Test
    public void fotoDihapusSebelumKabarnya() {
        viewModel.hapus(new Kabar("k1", "uid-ani", "Ani", "Judul", "Isi", 0, true));
        foto.jawab(null);

        assertEquals(List.of("hapus k1"), repository.permintaan);
    }
}
