package id.belajarandroid.tugas

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

data class IsianTugas(
    val judul: String = "",
    val catatan: String = "",
    val tenggat: Long? = null
)

@HiltViewModel
class SuntingViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: TugasRepository,
    private val jam: Jam
) : ViewModel() {
    // Namanya sama dengan properti di rute Sunting. Nilai 0 berarti tugas baru.
    private val id: Long = checkNotNull(savedStateHandle["id"])

    /** Isi yang ada di database, untuk mengetahui ada perubahan atau tidak. */
    private var asli = Tugas(judul = "")

    val baru: Boolean get() = id == 0L

    var isian by mutableStateOf(IsianTugas())
        private set
    var kesalahan by mutableStateOf<String?>(null)
        private set

    /** false selama tugas masih dibaca dari database. */
    var siap by mutableStateOf(false)
        private set

    /** true setelah disimpan, atau kalau tugasnya sudah tidak ada. */
    var tutup by mutableStateOf(false)
        private set

    val berubah: Boolean get() = isian != asli.jadiIsian()

    init {
        viewModelScope.launch {
            if (!baru) {
                val tugas = repository.ambil(id)
                if (tugas == null) {
                    tutup = true
                    return@launch
                }
                asli = tugas
                isian = tugas.jadiIsian()
            }
            siap = true
        }
    }

    fun ubahIsian(baru: IsianTugas) {
        isian = baru
        kesalahan = null
    }

    fun simpan() {
        val tenggatBaru = isian.tenggat != asli.tenggat
        val tenggat = isian.tenggat
        when {
            !siap || tutup -> return
            isian.judul.isBlank() -> kesalahan = "Tulis judul tugasnya dulu."
            tenggatBaru && tenggat != null && tenggat <= jam.sekarang() ->
                kesalahan = "Waktunya sudah lewat. Pilih waktu yang akan datang."
            else -> {
                siap = false
                viewModelScope.launch {
                    repository.simpan(hasil(tenggatBaru))
                    tutup = true
                }
            }
        }
    }

    /** Tugas yang tersimpan di database, untuk dihapus oleh layar daftar. */
    fun tugasAsli(): Tugas = asli

    private suspend fun hasil(tenggatBaru: Boolean): Tugas {
        // Dibaca ulang: tugasnya bisa sudah diselesaikan lewat notifikasi.
        val terkini = repository.ambil(id) ?: asli
        return terkini.copy(
            judul = isian.judul.trim(),
            catatan = isian.catatan.trim(),
            tenggat = isian.tenggat,
            diingatkan = terkini.diingatkan && !tenggatBaru
        )
    }

    private fun Tugas.jadiIsian() = IsianTugas(judul, catatan, tenggat)
}
