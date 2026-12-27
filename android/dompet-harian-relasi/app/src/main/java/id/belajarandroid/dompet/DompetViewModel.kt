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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DompetViewModel(
    private val pengeluaranDao: PengeluaranDao,
    kategoriDao: KategoriDao
) : ViewModel() {
    var kata by mutableStateOf("")
        private set

    private val _kategoriTerpilih = MutableStateFlow<Int?>(null)
    val kategoriTerpilih = _kategoriTerpilih.asStateFlow()

    val kategori: StateFlow<List<KategoriDenganTotal>> = kategoriDao.denganTotal()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** null berarti database belum selesai dibaca. */
    @OptIn(ExperimentalCoroutinesApi::class)
    val daftar: StateFlow<List<PengeluaranLengkap>?> =
        combine(snapshotFlow { kata.trim() }, _kategoriTerpilih) { kata, kategoriId ->
            kata to kategoriId
        }
            .flatMapLatest { (kata, kategoriId) -> pengeluaranDao.cari(kata, kategoriId) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun ubahKata(baru: String) {
        kata = baru
    }

    fun pilihKategori(id: Int?) {
        _kategoriTerpilih.value = id
    }

    fun tambah(nama: String, jumlah: Long, catatan: String, kategoriId: Int) {
        viewModelScope.launch {
            pengeluaranDao.tambah(
                Pengeluaran(
                    nama = nama,
                    jumlah = jumlah,
                    waktu = System.currentTimeMillis(),
                    catatan = catatan,
                    kategoriId = kategoriId
                )
            )
        }
    }

    fun ubah(pengeluaran: Pengeluaran) {
        viewModelScope.launch { pengeluaranDao.ubah(pengeluaran) }
    }

    fun hapus(pengeluaran: Pengeluaran) {
        viewModelScope.launch { pengeluaranDao.hapus(pengeluaran) }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val database = (this[APPLICATION_KEY] as AplikasiDompet).database
                DompetViewModel(database.pengeluaranDao(), database.kategoriDao())
            }
        }
    }
}
