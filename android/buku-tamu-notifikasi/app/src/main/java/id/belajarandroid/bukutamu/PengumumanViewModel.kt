package id.belajarandroid.bukutamu

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PengumumanViewModel(private val repository: PengumumanRepository) : ViewModel() {
    private val diizinkan = MutableStateFlow(false)

    /** Menyala hanya kalau dipilih pengguna dan notifikasinya tidak diblokir. */
    val aktif: StateFlow<Boolean> = combine(repository.aktif, diizinkan) { a, b -> a && b }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    var info by mutableStateOf<String?>(null)
        private set

    /** Dipanggil setiap kali layarnya tampil, karena izin bisa diubah di Pengaturan. */
    fun perbaruiIzin(boleh: Boolean) {
        diizinkan.value = boleh
    }

    fun nyalakan(boleh: Boolean) {
        perbaruiIzin(boleh)
        if (boleh) {
            ubah(true, "Pengumuman dinyalakan.")
        } else {
            info = "Izinkan notifikasi Buku Tamu di Pengaturan HP."
        }
    }

    fun matikan() = ubah(false, "Pengumuman dimatikan.")

    fun infoSudahTampil() {
        info = null
    }

    private fun ubah(aktif: Boolean, pesan: String) {
        viewModelScope.launch {
            repository.ubah(aktif)
            info = pesan
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val aplikasi = this[APPLICATION_KEY] as AplikasiBukuTamu
                PengumumanViewModel(aplikasi.pengumumanRepository)
            }
        }
    }
}
