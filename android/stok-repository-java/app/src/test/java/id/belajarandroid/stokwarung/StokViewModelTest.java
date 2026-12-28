package id.belajarandroid.stokwarung;

import static org.junit.Assert.assertEquals;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import java.util.List;

public class StokViewModelTest {

    @Rule
    public final InstantTaskExecutorRule langsung = new InstantTaskExecutorRule();

    private final StokRepositoryPalsu repository = new StokRepositoryPalsu();
    private StokViewModel viewModel;

    @Before
    public void siapkan() {
        viewModel = new StokViewModel(repository);
        viewModel.daftar().observeForever(daftar -> { });
    }

    @Test
    public void awalnyaMenampilkanSemuaMenurutNama() {
        assertEquals(List.of("cari '' NAMA"), repository.catatan);
    }

    @Test
    public void pencarianTetapBerlakuSaatUrutanDiganti() {
        viewModel.cari(" kopi ");
        viewModel.gantiUrutan(Urutan.STOK);

        assertEquals(List.of("cari '' NAMA", "cari 'kopi' NAMA", "cari 'kopi' STOK"),
                repository.catatan);
    }

    @Test
    public void barangDisimpanBersamaKategorinya() {
        viewModel.simpan(new Barang(0, "Teh", 8_000, 4, null), "Minuman");

        assertEquals("simpan Teh di 'Minuman'", repository.catatan.get(1));
    }
}
