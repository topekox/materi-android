package id.belajarandroid.catatan

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@HiltViewModel
class TulisViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: CatatanRepository,
    private val jam: Jam,
    private val lingkupAplikasi: CoroutineScope
) : ViewModel() {
    // Namanya sama dengan properti di rute Tulis.
    private val id: String = checkNotNull(savedStateHandle["id"])

    /** Isi yang terakhir disimpan, untuk mengetahui ada perubahan atau tidak. */
    private var tersimpan = Catatan(id = id, judul = "", isi = "", diubah = 0)

    var judul by mutableStateOf("")
        private set
    var isi by mutableStateOf("")
        private set

    /** false selama catatan masih dibaca dari database. */
    var siap by mutableStateOf(false)
        private set

    init {
        viewModelScope.launch {
            repository.ambil(id)?.let { catatan ->
                tersimpan = catatan
                judul = catatan.judul
                isi = catatan.isi
            }
            siap = true
        }
    }

    fun ubahJudul(baru: String) {
        judul = baru
    }

    fun ubahIsi(baru: String) {
        isi = baru
    }

    /** Dipanggil saat layar ditinggalkan. Tidak melakukan apa-apa kalau tidak ada perubahan. */
    fun simpan() {
        val sekarang = catatanSekarang()
        if (!siap || sekarang == tersimpan) return
        val baru = sekarang.copy(diubah = jam.sekarang())
        tersimpan = baru
        // Bukan viewModelScope: ViewModel ini bisa dihapus sebelum penyimpanan selesai.
        lingkupAplikasi.launch { repository.simpan(baru) }
    }

    /** Menghentikan penyimpanan otomatis, lalu mengembalikan catatan yang harus dihapus. */
    fun lepaskan(): Catatan {
        siap = false
        return catatanSekarang()
    }

    private fun catatanSekarang() = tersimpan.copy(judul = judul, isi = isi)
}
