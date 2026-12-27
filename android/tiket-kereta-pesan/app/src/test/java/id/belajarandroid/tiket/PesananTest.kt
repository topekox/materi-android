package id.belajarandroid.tiket

import androidx.lifecycle.SavedStateHandle
import org.junit.Assert.assertEquals
import org.junit.Test

class PesananTest {
    @Test
    fun totalMenghitungKelasBagasiDanJumlah() {
        val pesanan = Pesanan(kelas = Kelas.BISNIS, jumlah = 3, bagasi = true)

        assertEquals(675_000, pesanan.total)
        assertEquals("Rp675.000", rupiah(pesanan.total))
    }

    @Test
    fun jumlahTiketAntaraSatuDanEmpat() {
        val viewModel = PesanViewModel(SavedStateHandle())

        viewModel.kurangi()
        assertEquals(1, viewModel.pesanan.value.jumlah)

        repeat(10) { viewModel.tambah() }
        assertEquals(MAKS_TIKET, viewModel.pesanan.value.jumlah)
    }
}
