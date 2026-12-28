package id.belajarandroid.patungan;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.lifecycle.SavedStateHandle;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import java.util.List;

public class PatunganViewModelTest {

    private static final long SEKARANG = 1_700_000_000_000L;

    /** Di unit test tidak ada main thread Android, jadi LiveData dijalankan langsung. */
    @Rule
    public final InstantTaskExecutorRule langsung = new InstantTaskExecutorRule();

    private final SavedStateHandle simpanan = new SavedStateHandle();
    private final RiwayatRepositoryPalsu riwayat = new RiwayatRepositoryPalsu();
    private PatunganViewModel viewModel;

    @Before
    public void siapkan() {
        viewModel = buatViewModel();
    }

    @Test
    public void isianKosongBukanKesalahan() {
        assertNull(keadaan().hasil());
        assertNull(keadaan().kesalahan());
    }

    @Test
    public void hasilnyaMengikutiJumlahOrang() {
        viewModel.ubahIsian("100.000", 10, true);
        assertEquals(55_000, keadaan().hasil().perOrang());

        viewModel.ubahOrang(1);
        assertEquals(37_000, keadaan().hasil().perOrang());
    }

    @Test
    public void isianSalahMenghapusHasil() {
        viewModel.ubahIsian("100.000", 0, false);
        viewModel.ubahIsian("0", 0, false);

        assertNull(keadaan().hasil());
        assertEquals(KesalahanIsian.NOL, keadaan().kesalahan());
    }

    @Test
    public void jumlahOrangAdaBatasnya() {
        viewModel.ubahOrang(-1);
        assertEquals(2, keadaan().orang());

        viewModel.ubahOrang(100);
        assertEquals(50, keadaan().orang());
    }

    @Test
    public void menyimpanDenganWaktuSekarang() {
        viewModel.ubahIsian("90000", 0, false);

        assertTrue(viewModel.simpan(" Makan siang "));

        assertEquals(List.of(new Riwayat("Makan siang", 2, 45_000, SEKARANG)), riwayat.semua());
    }

    @Test
    public void tanpaHasilTidakAdaYangDisimpan() {
        assertFalse(viewModel.simpan("Makan siang"));

        assertTrue(riwayat.semua().isEmpty());
    }

    @Test
    public void jumlahOrangPulihSetelahDimatikanSistem() {
        viewModel.ubahOrang(3);

        PatunganViewModel yangBaru = buatViewModel();

        assertEquals(5, yangBaru.keadaan().getValue().orang());
    }

    private PatunganViewModel buatViewModel() {
        return new PatunganViewModel(simpanan, riwayat, () -> SEKARANG);
    }

    private KeadaanPatungan keadaan() {
        return viewModel.keadaan().getValue();
    }
}
