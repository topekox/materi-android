package id.belajarandroid.dompet

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DompetViewModel(private val dao: PengeluaranDao) : ViewModel() {
    /** null berarti database belum selesai dibaca. */
    val daftar: StateFlow<List<Pengeluaran>?> = dao.semua()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val total: StateFlow<Long> = dao.total()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    fun tambah(nama: String, jumlah: Long, kategori: String) {
        viewModelScope.launch {
            dao.tambah(
                Pengeluaran(
                    nama = nama.trim(),
                    jumlah = jumlah,
                    kategori = kategori,
                    waktu = System.currentTimeMillis()
                )
            )
        }
    }

    fun hapus(pengeluaran: Pengeluaran) {
        viewModelScope.launch { dao.hapus(pengeluaran) }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val aplikasi = this[APPLICATION_KEY] as AplikasiDompet
                DompetViewModel(aplikasi.database.pengeluaranDao())
            }
        }
    }
}
