package id.belajarandroid.restoran

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class RiwayatViewModel @Inject constructor(
    private val repository: RestoranRepository
) : ViewModel() {
    /** null berarti database belum selesai dibaca. */
    val semua: StateFlow<List<Pesanan>?> = repository.semuaPesanan
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    suspend fun pantau() {
        while (true) {
            repository.semuaPesanan.first()
                .filter { !it.status.selesai }
                .forEach { repository.segarkanPesanan(it.id) }
            delay(JEDA_PANTAU)
        }
    }
}
