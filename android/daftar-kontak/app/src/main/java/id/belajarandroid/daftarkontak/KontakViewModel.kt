package id.belajarandroid.daftarkontak

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class KeadaanDaftar(val kontak: List<Kontak>, val sedangMencari: Boolean)

class KontakViewModel(
    private val dao: KontakDao,
    private val simpanan: SavedStateHandle
) : ViewModel() {
    private val kata = simpanan.getStateFlow(KATA, "")

    val daftar: Flow<KeadaanDaftar> = combine(dao.semua(), kata) { semua, kata ->
        KeadaanDaftar(cari(semua, kata), sedangMencari = kata.isNotBlank())
    }

    private var terakhirDihapus: Kontak? = null

    fun ubahKata(baru: String) {
        simpanan[KATA] = baru
    }

    fun satu(id: Long): Flow<Kontak?> = dao.satu(id)

    fun simpan(kontak: Kontak) {
        viewModelScope.launch { dao.simpan(kontak) }
    }

    fun hapus(kontak: Kontak) {
        terakhirDihapus = kontak
        viewModelScope.launch { dao.hapus(kontak) }
    }

    fun urungkan() {
        terakhirDihapus?.let { simpan(it) }
        terakhirDihapus = null
    }

    companion object {
        private const val KATA = "kata"

        val Pabrik = viewModelFactory {
            initializer {
                val aplikasi = this[APPLICATION_KEY] as AplikasiKontak
                KontakViewModel(aplikasi.database.kontakDao(), createSavedStateHandle())
            }
        }
    }
}
