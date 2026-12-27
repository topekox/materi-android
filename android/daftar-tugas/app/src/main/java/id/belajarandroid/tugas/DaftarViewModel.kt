package id.belajarandroid.tugas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val SATU_MENIT = 60_000L

data class KeadaanDaftar(
    /** null berarti data belum selesai dibaca. */
    val kelompok: Map<Kelompok, List<Tugas>>? = null,
    val sekarang: Long = 0,
    /** Baru saja dihapus dan masih bisa dikembalikan. */
    val terhapus: Tugas? = null
)

@HiltViewModel
class DaftarViewModel @Inject constructor(
    private val repository: TugasRepository,
    private val jam: Jam
) : ViewModel() {
    private val terhapus = MutableStateFlow<Tugas?>(null)

    /** Berdetak setiap pergantian menit, supaya tugas pindah ke Terlambat dengan sendirinya. */
    private val detak = flow {
        while (true) {
            val sekarang = jam.sekarang()
            emit(sekarang)
            delay(SATU_MENIT - sekarang % SATU_MENIT)
        }
    }

    val keadaan: StateFlow<KeadaanDaftar> =
        combine(repository.semua, detak, terhapus) { daftar, sekarang, terhapus ->
            KeadaanDaftar(kelompokkan(daftar, sekarang), sekarang, terhapus)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), KeadaanDaftar())

    fun ubahSelesai(tugas: Tugas) {
        viewModelScope.launch { repository.ubahSelesai(tugas.id, !tugas.selesai) }
    }

    fun hapus(tugas: Tugas) {
        viewModelScope.launch {
            repository.hapus(tugas)
            terhapus.value = tugas
        }
    }

    fun urungkanHapus() {
        val tugas = terhapus.value ?: return
        terhapus.value = null
        viewModelScope.launch { repository.simpan(tugas) }
    }

    /** Dipanggil layar setelah pesannya hilang. */
    fun pesanSelesai() {
        terhapus.value = null
    }
}
