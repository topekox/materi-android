package id.belajarandroid.dompet

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Semua yang dibutuhkan layar, dalam satu objek. */
data class KeadaanDompet(
    /** null berarti data belum selesai dibaca. */
    val daftar: List<PengeluaranLengkap>? = null,
    val kategori: List<KategoriDenganTotal> = emptyList(),
    val kategoriTerpilih: Int? = null,
    val ringkasan: Ringkasan = Ringkasan(),
    /** Baru saja dihapus dan masih bisa dikembalikan. */
    val terhapus: Pengeluaran? = null
)

class DompetViewModel(private val repository: DompetRepository) : ViewModel() {
    var kata by mutableStateOf("")
        private set

    private val kategoriTerpilih = MutableStateFlow<Int?>(null)
    private val terhapus = MutableStateFlow<Pengeluaran?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    private val daftar: Flow<List<PengeluaranLengkap>> =
        combine(snapshotFlow { kata }, kategoriTerpilih) { kata, kategoriId -> kata to kategoriId }
            .flatMapLatest { (kata, kategoriId) -> repository.cari(kata, kategoriId) }

    val keadaan: StateFlow<KeadaanDompet> = combine(
        daftar,
        repository.kategori,
        kategoriTerpilih,
        repository.ringkasan,
        terhapus
    ) { daftar, kategori, kategoriTerpilih, ringkasan, terhapus ->
        KeadaanDompet(daftar, kategori, kategoriTerpilih, ringkasan, terhapus)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), KeadaanDompet())

    fun ubahKata(baru: String) {
        kata = baru
    }

    fun pilihKategori(id: Int?) {
        kategoriTerpilih.value = id
    }

    fun simpan(pengeluaran: Pengeluaran) {
        viewModelScope.launch { repository.simpan(pengeluaran) }
    }

    fun ubahAnggaran(jumlah: Long) {
        viewModelScope.launch { repository.ubahAnggaran(jumlah) }
    }

    fun hapus(pengeluaran: Pengeluaran) {
        viewModelScope.launch {
            repository.hapus(pengeluaran)
            terhapus.value = pengeluaran
        }
    }

    fun urungkanHapus() {
        val pengeluaran = terhapus.value ?: return
        terhapus.value = null
        simpan(pengeluaran)
    }

    /** Dipanggil layar setelah pesannya hilang. */
    fun pesanSelesai() {
        terhapus.value = null
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                DompetViewModel((this[APPLICATION_KEY] as AplikasiDompet).repository)
            }
        }
    }
}
