package id.belajarandroid.restoran

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

const val JEDA_PANTAU = 3_000L

@HiltViewModel
class PesananViewModel @Inject constructor(
    private val repository: RestoranRepository,
    simpanan: SavedStateHandle
) : ViewModel() {
    private val id = simpanan.toRoute<RutePesanan>().id

    val pesanan: StateFlow<Pesanan?> = repository.pesanan(id)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    var terhubung by mutableStateOf(true)
        private set
    var masalah by mutableStateOf<String?>(null)
        private set

    /** Bertanya ke server berulang kali sampai pesanannya selesai. */
    suspend fun pantau() {
        while (repository.pesanan(id).first()?.status?.selesai == false) {
            val hasil = repository.segarkanPesanan(id)
            terhubung = hasil != Hasil.TidakPasti
            if (hasil is Hasil.Ditolak) masalah = hasil.pesan
            delay(JEDA_PANTAU)
        }
    }

    fun batalkan() {
        viewModelScope.launch {
            masalah = when (val hasil = repository.batalkan(id)) {
                is Hasil.Berhasil -> null
                is Hasil.Ditolak -> hasil.pesan
                Hasil.TidakPasti -> TIDAK_TERHUBUNG
            }
        }
    }
}
