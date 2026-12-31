package id.belajarandroid.absensi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class BerandaViewModel @Inject constructor(private val dao: AbsensiDao) : ViewModel() {
    private val _tanggal = MutableStateFlow(tanggalDari(System.currentTimeMillis()))
    val tanggal: StateFlow<String> = _tanggal.asStateFlow()

    /** null berarti database belum selesai dibaca. */
    val kehadiran: StateFlow<List<Kehadiran>?> = _tanggal
        .flatMapLatest { dao.hariIni(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /** Aplikasi bisa saja dibiarkan terbuka sampai besok pagi. */
    fun perbaruiTanggal() {
        _tanggal.value = tanggalDari(System.currentTimeMillis())
    }

    fun simpan(karyawan: Karyawan) {
        viewModelScope.launch {
            if (karyawan.id == 0L) dao.tambah(karyawan) else dao.ubahNama(karyawan.id, karyawan.nama)
        }
    }

    fun hapusWajah(karyawan: Karyawan) {
        viewModelScope.launch { dao.hapusWajah(karyawan.id) }
    }

    fun hapus(karyawan: Karyawan) {
        viewModelScope.launch { dao.hapusKaryawan(karyawan.id) }
    }
}
