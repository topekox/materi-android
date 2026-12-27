package id.belajarandroid.catatan

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class KeadaanDaftar(
    /** null berarti data belum selesai dibaca. */
    val daftar: List<Catatan>? = null,
    val urutan: Urutan = Urutan.TERBARU,
    /** Baru saja dihapus dan masih bisa dikembalikan. */
    val terhapus: Catatan? = null
)

@HiltViewModel
class DaftarViewModel @Inject constructor(
    private val repository: CatatanRepository
) : ViewModel() {
    var kata by mutableStateOf("")
        private set

    private val terhapus = MutableStateFlow<Catatan?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    private val daftar: Flow<List<Catatan>> =
        snapshotFlow { kata }.flatMapLatest { repository.cari(it) }

    val keadaan: StateFlow<KeadaanDaftar> =
        combine(daftar, repository.urutan, terhapus) { daftar, urutan, terhapus ->
            KeadaanDaftar(daftar, urutan, terhapus)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), KeadaanDaftar())

    fun ubahKata(baru: String) {
        kata = baru
    }

    fun ubahUrutan(urutan: Urutan) {
        viewModelScope.launch { repository.ubahUrutan(urutan) }
    }

    fun ubahSematan(catatan: Catatan) {
        viewModelScope.launch { repository.ubahSematan(catatan.id) }
    }

    fun hapus(catatan: Catatan) {
        viewModelScope.launch {
            repository.hapus(catatan)
            terhapus.value = catatan
        }
    }

    fun urungkanHapus() {
        val catatan = terhapus.value ?: return
        terhapus.value = null
        viewModelScope.launch { repository.simpan(catatan) }
    }

    /** Dipanggil layar setelah pesannya hilang. */
    fun pesanSelesai() {
        terhapus.value = null
    }
}
