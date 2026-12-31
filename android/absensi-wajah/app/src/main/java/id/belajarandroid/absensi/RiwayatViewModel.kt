package id.belajarandroid.absensi

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class RiwayatViewModel @Inject constructor(
    dao: AbsensiDao,
    private val simpanan: SavedStateHandle
) : ViewModel() {
    val hariIni: String = tanggalDari(System.currentTimeMillis())
    val tanggal: StateFlow<String> = simpanan.getStateFlow("tanggal", hariIni)

    val kehadiran: StateFlow<List<Kehadiran>?> = tanggal
        .flatMapLatest { dao.riwayat(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun geser(hari: Int) {
        simpanan["tanggal"] = geserTanggal(tanggal.value, hari)
    }
}
