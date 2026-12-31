package id.belajarandroid.absensi

import android.os.SystemClock
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

@HiltViewModel
class KameraViewModel @Inject constructor(
    private val dao: AbsensiDao,
    simpanan: SavedStateHandle
) : ViewModel() {
    private val rute = simpanan.toRoute<RuteKamera>()
    private val pemeriksa = PemeriksaKedip()

    val jenis: Jenis = rute.jenis
    var nama by mutableStateOf("")
        private set
    var petunjuk by mutableStateOf(Petunjuk.CARI)
        private set

    /** Terisi setelah absennya disimpan, atau ditolak karena sudah ada. */
    var hasil by mutableStateOf<String?>(null)
        private set

    init {
        viewModelScope.launch { nama = dao.karyawan(rute.idKaryawan)?.nama.orEmpty() }
    }

    fun saatWajah(semua: List<Wajah>) {
        if (petunjuk == Petunjuk.SELESAI) return
        petunjuk = pemeriksa.periksa(semua, SystemClock.elapsedRealtime())
        if (petunjuk == Petunjuk.SELESAI) catat()
    }

    private fun catat() {
        viewModelScope.launch {
            val waktu = System.currentTimeMillis()
            val tercatat = dao.catat(rute.idKaryawan, jenis, tanggalDari(waktu), waktu, Cara.NAMA)
            hasil = if (tercatat) {
                "$nama, ${jenis.label.lowercase()} pukul ${teksJam(waktu)}"
            } else {
                "Absen ini sudah tercatat sebelumnya."
            }
        }
    }
}
