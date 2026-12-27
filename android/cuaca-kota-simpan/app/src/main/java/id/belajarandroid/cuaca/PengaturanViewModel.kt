package id.belajarandroid.cuaca

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PengaturanViewModel(private val penyimpanan: PenyimpananPengaturan) : ViewModel() {
    /** null berarti pengaturan belum selesai dibaca. */
    val pengaturan: StateFlow<Pengaturan?> = penyimpanan.pengaturan
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    fun ubahTema(tema: PilihanTema) {
        viewModelScope.launch { penyimpanan.ubahTema(tema) }
    }

    fun ubahWarnaDinamis(menyala: Boolean) {
        viewModelScope.launch { penyimpanan.ubahWarnaDinamis(menyala) }
    }

    fun ubahFahrenheit(menyala: Boolean) {
        viewModelScope.launch { penyimpanan.ubahFahrenheit(menyala) }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val aplikasi = checkNotNull(this[APPLICATION_KEY])
                PengaturanViewModel(PenyimpananPengaturan(aplikasi.dataStore))
            }
        }
    }
}
