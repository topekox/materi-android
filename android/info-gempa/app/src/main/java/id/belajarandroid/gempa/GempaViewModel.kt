package id.belajarandroid.gempa

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DataGempa(val gempa: List<Gempa> = emptyList(), val diperbarui: Long? = null)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class GempaViewModel @Inject constructor(
    private val repository: GempaRepository,
    private val simpanan: SavedStateHandle
) : ViewModel() {
    val jenis: StateFlow<Jenis> = simpanan.getStateFlow("jenis", Jenis.BESAR)
    val idDipilih: StateFlow<String?> = simpanan.getStateFlow("dipilih", null)

    val data: StateFlow<DataGempa> = jenis
        .flatMapLatest { jenis ->
            combine(repository.gempa(jenis), repository.pembaruan(jenis)) { gempa, pembaruan ->
                DataGempa(gempa, pembaruan?.waktu)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DataGempa())

    var memuat by mutableStateOf(false)
        private set
    var masalah by mutableStateOf<String?>(null)
        private set

    private var pekerjaan: Job? = null

    init {
        segarkan()
    }

    fun pilihJenis(baru: Jenis) {
        if (baru == jenis.value) return
        simpanan["jenis"] = baru
        simpanan["dipilih"] = null
        segarkan()
    }

    /** Mengetuk gempa yang sama sekali lagi membatalkan pilihannya. */
    fun pilih(id: String?) {
        simpanan["dipilih"] = id.takeIf { it != idDipilih.value }
    }

    fun segarkan() {
        pekerjaan?.cancel()
        pekerjaan = viewModelScope.launch {
            memuat = true
            masalah = null
            val hasil = repository.segarkan(jenis.value)
            masalah = (hasil as? Hasil.Gagal)?.pesan
            memuat = false
        }
    }
}
