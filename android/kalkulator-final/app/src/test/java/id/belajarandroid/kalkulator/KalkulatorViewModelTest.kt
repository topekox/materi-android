package id.belajarandroid.kalkulator

import androidx.lifecycle.SavedStateHandle
import org.junit.Assert.assertEquals
import org.junit.Test

class KalkulatorViewModelTest {
    @Test
    fun hitunganKembaliSetelahAplikasiDimatikanSistem() {
        val simpanan = SavedStateHandle()
        val lama = KalkulatorViewModel(simpanan)
        lama.tekan(Tombol.Angka('7'))
        lama.tekan(Tombol.Operator('×'))

        // ViewModel baru dengan simpanan yang sama, seperti saat aplikasi dibuka lagi.
        val baru = KalkulatorViewModel(simpanan)

        assertEquals("7×", baru.keadaan.value.ekspresi)
    }
}
