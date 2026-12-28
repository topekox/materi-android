package id.belajarandroid.patungan;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

@RunWith(AndroidJUnit4.class)
public class RiwayatPreferensiTest {

    private static final Riwayat MAKAN = new Riwayat("Makan \"siang\"", 3, 36_667, 1_000);
    private static final Riwayat BENSIN = new Riwayat("Bensin", 4, 25_000, 2_000);

    @Before
    public void kosongkan() {
        repositoryBaru().hapusSemua();
    }

    @Test
    public void yangTerbaruPalingAtas() {
        repositoryBaru().simpan(MAKAN);
        repositoryBaru().simpan(BENSIN);

        assertEquals(List.of(BENSIN, MAKAN), repositoryBaru().semua());
    }

    @Test
    public void setelahDihapusKosong() {
        repositoryBaru().simpan(MAKAN);
        repositoryBaru().hapusSemua();

        assertTrue(repositoryBaru().semua().isEmpty());
    }

    private static RiwayatRepository repositoryBaru() {
        return new RiwayatPreferensi(ApplicationProvider.getApplicationContext());
    }
}
