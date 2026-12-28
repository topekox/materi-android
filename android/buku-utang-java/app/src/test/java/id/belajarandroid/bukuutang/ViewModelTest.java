package id.belajarandroid.bukuutang;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.lifecycle.SavedStateHandle;

import org.junit.Rule;
import org.junit.Test;

import java.util.List;
import java.util.Map;

import id.belajarandroid.bukuutang.RincianViewModel.Pesan;

public class ViewModelTest {

    @Rule
    public final InstantTaskExecutorRule langsung = new InstantTaskExecutorRule();

    private final UtangRepositoryPalsu repository = new UtangRepositoryPalsu();

    @Test
    public void pencarianDirapikanDanTidakDiulang() {
        DaftarViewModel viewModel = new DaftarViewModel(repository);
        viewModel.daftar().observeForever(daftar -> { });
        repository.catatan.clear();

        viewModel.cari("budi");
        viewModel.cari("budi ");

        assertEquals(List.of("cari 'budi'"), repository.catatan);
    }

    @Test
    public void orangBaruLangsungDibukaSekali() {
        DaftarViewModel viewModel = new DaftarViewModel(repository);
        repository.catatan.clear();

        viewModel.tambahOrang("  ");
        assertNull(viewModel.dibuka().getValue());

        viewModel.tambahOrang(" Siti ");
        assertEquals(List.of("orang 'Siti'"), repository.catatan);
        assertEquals(Long.valueOf(7), viewModel.dibuka().getValue());

        viewModel.sudahDibuka();
        assertNull(viewModel.dibuka().getValue());
    }

    @Test
    public void pembayaranDicatatSebagaiMinus() {
        RincianViewModel viewModel = rincian();

        viewModel.utang(50_000, " Beras ");
        viewModel.bayar(20_000, "");

        assertEquals(50_000, repository.tercatat.get(0).jumlah());
        assertEquals("Beras", repository.tercatat.get(0).keterangan());
        assertEquals(-20_000, repository.tercatat.get(1).jumlah());
        assertEquals(3, repository.tercatat.get(1).orangId());
    }

    @Test
    public void pembayaranYangDitolakMemunculkanPesan() {
        RincianViewModel viewModel = rincian();
        repository.diterima = false;

        viewModel.bayar(90_000, "");

        assertEquals(Pesan.MELEBIHI_SISA, viewModel.pesan().getValue());
    }

    @Test
    public void urungkanMengembalikanCatatanDanJatuhTempo() {
        RincianViewModel viewModel = rincian();
        Transaksi catatan = new Transaksi(9, 3, 50_000, "Beras", 1_000);

        viewModel.batalkan(catatan);
        assertEquals(Pesan.TERHAPUS, viewModel.pesan().getValue());
        viewModel.urungkan();

        assertEquals(List.of(catatan), repository.tercatat);
        assertEquals(List.of("tempo 3 20000"), repository.catatan);
    }

    private RincianViewModel rincian() {
        return new RincianViewModel(
                new SavedStateHandle(Map.of(RincianViewModel.ID_ORANG, 3L)), repository);
    }
}
