package id.belajarandroid.kabarrt;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import com.google.firebase.database.DatabaseException;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import java.util.List;
import java.util.concurrent.TimeoutException;

public class TulisViewModelTest {

    @Rule
    public final InstantTaskExecutorRule aturan = new InstantTaskExecutorRule();

    private final AkunRepositoryPalsu akun = new AkunRepositoryPalsu();
    private final KabarRepositoryPalsu kabar = new KabarRepositoryPalsu();
    private final FotoRepositoryPalsu foto = new FotoRepositoryPalsu();
    /** Hasil pengecil foto. null berarti fotonya rusak. */
    private byte[] jpeg = new byte[10];
    private final String pilihan = "content://foto/1";
    private final TulisViewModel viewModel = new TulisViewModel(
            akun, kabar, foto, (uri, hasil) -> hasil.accept(jpeg));

    @Before
    public void masuk() {
        akun.pengguna.setValue(new Pengguna("uid-ani", "Ani", "ani@example.com"));
    }

    @Test
    public void kabarKosongTidakDikirim() {
        viewModel.kirim("Judul", "");

        assertTrue(kabar.permintaan.isEmpty());
        assertEquals(R.string.isi_dulu, (int) viewModel.pesan().getValue());
    }

    @Test
    public void berhasilMenutupLayar() {
        viewModel.kirim("Kerja bakti", "Minggu jam 7");
        assertEquals(true, viewModel.sibuk().getValue());

        kabar.jawab(null);

        assertEquals(true, viewModel.terkirim().getValue());
        assertNull(viewModel.pesan().getValue());
    }

    @Test
    public void mengirimUlangMemakaiIdYangSama() {
        viewModel.kirim("Kerja bakti", "Minggu jam 7");
        kabar.jawab(new TimeoutException());
        assertEquals(R.string.belum_dijawab, (int) viewModel.pesan().getValue());

        viewModel.kirim("Kerja bakti", "Minggu jam 7");

        assertEquals(List.of("simpan kabar1 Kerja bakti", "simpan kabar1 Kerja bakti"),
                kabar.permintaan);
    }

    @Test
    public void ditolakRulesMenampilkanPesan() {
        viewModel.kirim("Kerja bakti", "Minggu jam 7");

        kabar.jawab(new DatabaseException("Permission denied"));

        assertEquals(R.string.ditolak, (int) viewModel.pesan().getValue());
        assertEquals(false, viewModel.terkirim().getValue());
    }

    @Test
    public void kabarDisimpanSetelahFotonyaSampai() {
        viewModel.pilihFoto(pilihan);
        viewModel.kirim("Kerja bakti", "Minggu jam 7");
        assertEquals(List.of("unggah uid-ani/kabar1"), foto.permintaan);
        assertEquals(50, (int) viewModel.kemajuan().getValue());
        assertTrue(kabar.permintaan.isEmpty());

        foto.jawab(null);

        assertEquals(List.of("simpan kabar1 Kerja bakti berfoto"), kabar.permintaan);
    }

    @Test
    public void fotoYangSudahSampaiTidakDiunggahLagi() {
        viewModel.pilihFoto(pilihan);
        viewModel.kirim("Kerja bakti", "Minggu jam 7");
        foto.jawab(null);
        kabar.jawab(new TimeoutException());

        viewModel.kirim("Kerja bakti", "Minggu jam 7");

        assertEquals(1, foto.permintaan.size());
        assertEquals(2, kabar.permintaan.size());
    }

    @Test
    public void fotoRusakTidakDiunggah() {
        jpeg = null;
        viewModel.pilihFoto(pilihan);

        viewModel.kirim("Kerja bakti", "Minggu jam 7");

        assertTrue(foto.permintaan.isEmpty());
        assertEquals(R.string.foto_rusak, (int) viewModel.pesan().getValue());
        assertEquals(false, viewModel.sibuk().getValue());
    }
}
