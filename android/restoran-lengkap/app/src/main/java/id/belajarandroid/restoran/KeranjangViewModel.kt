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
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class KeranjangViewModel @Inject constructor(
    private val repository: RestoranRepository
) : ViewModel() {
    /** null berarti database belum selesai dibaca. */
    val isi: StateFlow<List<IsiKeranjang>?> = repository.keranjang
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val pengiriman: StateFlow<Pengiriman?> = repository.pengiriman
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    var mengirim by mutableStateOf(false)
        private set
    var masalah by mutableStateOf<String?>(null)
        private set
    var idPesananBaru by mutableStateOf<String?>(null)
        private set

    fun ubahJumlah(menuId: Int, selisih: Int) {
        viewModelScope.launch { repository.ubahJumlah(menuId, selisih) }
    }

    fun ubahCatatan(menuId: Int, catatan: String) {
        viewModelScope.launch { repository.ubahCatatan(menuId, catatan) }
    }

    fun pesan(meja: Int) {
        if (mengirim) return
        mengirim = true
        masalah = null
        viewModelScope.launch {
            when (val hasil = repository.pesan(meja)) {
                is Hasil.Berhasil -> idPesananBaru = hasil.data.id
                is Hasil.Ditolak -> {
                    masalah = hasil.pesan
                    repository.segarkanMenu()
                }
                Hasil.TidakPasti -> Unit
            }
            mengirim = false
        }
    }
}
