package id.belajarandroid.album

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

/** Pesan yang tampil di Snackbar. */
sealed interface Info {
    data class Terhapus(val foto: Foto) : Info
    data class GagalDitambah(val jumlah: Int) : Info
}

/** Foto yang sedang disalin: sudah berapa, dari berapa. */
data class Kemajuan(val selesai: Int, val jumlah: Int)

@HiltViewModel
class AlbumViewModel @Inject constructor(
    private val repository: AlbumRepository
) : ViewModel() {
    /** null berarti data belum selesai dibaca. */
    val semua: StateFlow<List<Foto>?> =
        repository.semua.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    var hanyaFavorit by mutableStateOf(false)
        private set
    var kemajuan by mutableStateOf<Kemajuan?>(null)
        private set
    var info by mutableStateOf<Info?>(null)
        private set

    fun saring(hanyaFavorit: Boolean) {
        this.hanyaFavorit = hanyaFavorit
    }

    /** [setelahnya] dijalankan setelah semua foto disalin, berhasil atau tidak. */
    fun tambah(sumber: List<String>, setelahnya: () -> Unit = {}) {
        if (sumber.isEmpty() || kemajuan != null) return
        kemajuan = Kemajuan(0, sumber.size)
        viewModelScope.launch {
            var gagal = 0
            sumber.forEachIndexed { i, alamat ->
                if (!repository.tambah(alamat)) gagal++
                kemajuan = Kemajuan(i + 1, sumber.size)
            }
            kemajuan = null
            if (gagal > 0) info = Info.GagalDitambah(gagal)
            setelahnya()
        }
    }

    fun ubahFavorit(foto: Foto) {
        viewModelScope.launch { repository.ubahFavorit(foto.id) }
    }

    fun ubahKeterangan(foto: Foto, keterangan: String) {
        viewModelScope.launch { repository.ubahKeterangan(foto.id, keterangan) }
    }

    fun hapus(foto: Foto) {
        viewModelScope.launch {
            repository.hapus(foto)
            info = Info.Terhapus(foto)
        }
    }

    fun urungkanHapus(foto: Foto) {
        info = null
        viewModelScope.launch {
            repository.kembalikan(foto)
            repository.bersihkan()
        }
    }

    /** Pesannya sudah hilang, jadi foto yang dihapus tidak bisa dikembalikan lagi. */
    fun infoSudahTampil() {
        info = null
        viewModelScope.launch { repository.bersihkan() }
    }
}
