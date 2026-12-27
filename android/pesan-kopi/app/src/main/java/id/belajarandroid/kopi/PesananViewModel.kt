package id.belajarandroid.kopi

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.StateFlow

class PesananViewModel(private val simpanan: SavedStateHandle) : ViewModel() {
    val pesanan: StateFlow<List<Pilihan>> = simpanan.getStateFlow(KUNCI, arrayListOf())

    fun tambah(pilihan: Pilihan) {
        simpanan[KUNCI] = ArrayList(pesanan.value + pilihan)
    }

    fun kosongkan() {
        simpanan[KUNCI] = arrayListOf<Pilihan>()
    }

    private companion object {
        const val KUNCI = "pesanan"
    }
}
