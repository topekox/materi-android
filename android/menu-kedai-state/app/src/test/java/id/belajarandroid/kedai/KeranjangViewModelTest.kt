package id.belajarandroid.kedai

import androidx.lifecycle.SavedStateHandle
import org.junit.Assert.assertEquals
import org.junit.Test

class KeranjangViewModelTest {
    private val viewModel = KeranjangViewModel(SavedStateHandle())
    private val kopi = contohMenu[0]
    private val teh = contohMenu[1]
    private val roti = contohMenu[2]

    @Test
    fun totalMenghitungSemuaPesanan() {
        viewModel.tambah(kopi)
        viewModel.tambah(kopi)
        viewModel.tambah(teh)

        assertEquals(51000, viewModel.keadaan.value.total)
    }

    @Test
    fun menuHabisTidakBisaDipesan() {
        viewModel.tambah(roti)

        assertEquals(0, viewModel.keadaan.value.total)
    }

    @Test
    fun pesananDihapusSaatJumlahnyaNol() {
        viewModel.tambah(kopi)
        viewModel.kurangi(kopi)

        assertEquals(emptyMap<Int, Int>(), viewModel.keadaan.value.pesanan)
    }
}
