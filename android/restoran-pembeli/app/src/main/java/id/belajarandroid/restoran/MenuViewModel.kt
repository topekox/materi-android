package id.belajarandroid.restoran

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

const val TIDAK_TERHUBUNG = "Tidak bisa terhubung ke server restoran."

@HiltViewModel
class MenuViewModel @Inject constructor(
    private val repository: RestoranRepository
) : ViewModel() {
    val menu: StateFlow<List<Menu>> = repository.menu
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val keranjang: StateFlow<List<IsiKeranjang>> = repository.keranjang
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val terkunci: StateFlow<Boolean> = repository.pengiriman.map { it != null }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    var memuat by mutableStateOf(false)
        private set
    var masalah by mutableStateOf<String?>(null)
        private set

    init {
        segarkan()
    }

    fun segarkan() {
        if (memuat) return
        memuat = true
        viewModelScope.launch {
            masalah = when (val hasil = repository.segarkanMenu()) {
                is Hasil.Berhasil -> null
                is Hasil.Ditolak -> hasil.pesan
                Hasil.TidakPasti -> TIDAK_TERHUBUNG
            }
            memuat = false
        }
    }

    fun ubahJumlah(menu: Menu, selisih: Int) {
        viewModelScope.launch { repository.ubahJumlah(menu.id, selisih) }
    }
}
