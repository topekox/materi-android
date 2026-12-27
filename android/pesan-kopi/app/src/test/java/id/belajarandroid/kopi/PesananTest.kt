package id.belajarandroid.kopi

import androidx.lifecycle.SavedStateHandle
import org.junit.Assert.assertEquals
import org.junit.Test

class PesananTest {
    @Test
    fun hargaMengikutiUkuran() {
        assertEquals(18_000, Pilihan(Minuman.KOPI_SUSU, Ukuran.KECIL).harga)
        assertEquals(26_000, Pilihan(Minuman.KOPI_SUSU, Ukuran.BESAR).harga)
    }

    @Test
    fun pesananBertambahLaluKosong() {
        val viewModel = PesananViewModel(SavedStateHandle())

        viewModel.tambah(Pilihan(Minuman.TEH_MELATI, Ukuran.SEDANG))
        viewModel.tambah(Pilihan(Minuman.TEH_MELATI, Ukuran.SEDANG))
        assertEquals(2, viewModel.pesanan.value.size)

        viewModel.kosongkan()
        assertEquals(0, viewModel.pesanan.value.size)
    }
}
