package id.belajarandroid.kabarrt;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;

import org.junit.Rule;
import org.junit.Test;

public class MasukViewModelTest {

    @Rule
    public final InstantTaskExecutorRule aturan = new InstantTaskExecutorRule();

    private final AkunRepositoryPalsu akun = new AkunRepositoryPalsu();
    private final MasukViewModel viewModel = new MasukViewModel(akun);

    @Test
    public void isianSalahTidakDikirim() {
        viewModel.gantiMode();

        viewModel.kirim("", "ani", "pendek");

        KesalahanIsian kesalahan = viewModel.kesalahan().getValue();
        assertEquals(new KesalahanIsian(
                R.string.isi_nama, R.string.isi_email, R.string.sandi_pendek), kesalahan);
        assertEquals("", akun.permintaan);
    }

    @Test
    public void masukTidakMemeriksaNamaDanPanjangSandi() {
        viewModel.kirim("", "ani@example.com", "lama");

        assertEquals("masuk ani@example.com;", akun.permintaan);
    }

    @Test
    public void ketukanKeduaDiabaikanSelamaSibuk() {
        viewModel.kirim("", "ani@example.com", "rahasia123");
        viewModel.kirim("", "ani@example.com", "rahasia123");

        assertEquals("masuk ani@example.com;", akun.permintaan);
        assertEquals(true, viewModel.sibuk().getValue());
    }

    @Test
    public void sandiSalahMenampilkanPesan() {
        viewModel.kirim("", "ani@example.com", "rahasia123");

        akun.jawab(new FirebaseAuthInvalidCredentialsException("KODE", "salah"));

        assertEquals(R.string.salah_sandi, (int) viewModel.pesan().getValue());
        assertEquals(false, viewModel.sibuk().getValue());
    }

    @Test
    public void sandiLemahTidakDianggapSandiSalah() {
        assertEquals(R.string.sandi_lemah, PesanAkun.untuk(
                new FirebaseAuthWeakPasswordException("KODE", "lemah", "terlalu pendek")));
    }

    @Test
    public void lupaSandiMenampilkanPemberitahuan() {
        viewModel.lupaSandi("ani@example.com");
        akun.jawab(null);

        assertEquals("reset ani@example.com;", akun.permintaan);
        assertEquals(R.string.reset_terkirim, (int) viewModel.pesan().getValue());
    }

    @Test
    public void gantiModeMenghapusPesanLama() {
        viewModel.kirim("", "ani@example.com", "rahasia123");
        akun.jawab(new FirebaseNetworkException("putus"));

        viewModel.gantiMode();

        assertNull(viewModel.pesan().getValue());
    }
}
