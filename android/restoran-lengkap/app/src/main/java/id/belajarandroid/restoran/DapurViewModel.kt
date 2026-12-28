package id.belajarandroid.restoran

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Jeda setelah kartu berpindah, supaya ketukan ganda tidak mengenai kartu lain. */
const val JEDA_KETUK = 500L

@HiltViewModel
class DapurViewModel @Inject constructor(
    private val petugas: PetugasRepository,
    private val restoran: RestoranRepository
) : ViewModel() {
    val menu: StateFlow<List<Menu>> = restoran.menu
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** null berarti server belum menjawab. */
    var antrean by mutableStateOf<List<Pesanan>?>(null)
        private set
    var terhubung by mutableStateOf(true)
        private set
    var sibuk by mutableStateOf(false)
        private set
    var masalah by mutableStateOf<String?>(null)
        private set

    suspend fun pantau() {
        restoran.segarkanMenu()
        while (true) {
            segarkan()
            delay(JEDA_PANTAU)
        }
    }

    private suspend fun segarkan() {
        val hasil = petugas.pesanan(Status.BARU, Status.DIMASAK)
        terhubung = hasil != Hasil.TidakPasti
        if (hasil is Hasil.Berhasil) antrean = hasil.data
    }

    fun mulaiMasak(pesanan: Pesanan) = kerjakan { petugas.ubahStatus(pesanan.id, Status.DIMASAK) }

    fun selesaiMasak(pesanan: Pesanan) = kerjakan { petugas.ubahStatus(pesanan.id, Status.SIAP) }

    fun ubahMenu(menu: Menu, tersedia: Boolean) = kerjakan {
        petugas.ubahMenu(menu.id, tersedia).also { restoran.segarkanMenu() }
    }

    private fun kerjakan(aksi: suspend () -> Hasil<*>) {
        if (sibuk) return
        sibuk = true
        viewModelScope.launch {
            masalah = aksi().masalah()
            segarkan()
            delay(JEDA_KETUK)
            sibuk = false
        }
    }
}
