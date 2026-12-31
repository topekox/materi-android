package id.belajarandroid.absensi

import android.graphics.Bitmap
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
class DaftarWajahViewModel @Inject constructor(
    private val dao: AbsensiDao,
    private val wajahRepository: WajahRepository,
    private val pengenal: PengenalWajah,
    simpanan: SavedStateHandle
) : ViewModel() {
    private val idKaryawan = simpanan.toRoute<RuteDaftarWajah>().idKaryawan
    private val pengumpul = PengumpulCiri(jumlah = 10)
    private var selesai = false

    var nama by mutableStateOf("")
        private set

    /** Kapan orangnya menyetujui. Kamera baru dibuka setelah ini terisi. */
    var disetujui by mutableStateOf<Long?>(null)
        private set
    var petunjuk by mutableStateOf(Petunjuk.CARI)
        private set
    var hasil by mutableStateOf<String?>(null)
        private set

    init {
        viewModelScope.launch { nama = dao.karyawan(idKaryawan)?.nama.orEmpty() }
    }

    fun setuju() {
        disetujui = System.currentTimeMillis()
    }

    fun ambilCiri(gambar: Bitmap, wajah: Wajah): FloatArray? = wajah.titik?.let { pengenal.ciri(gambar, it) }

    fun saatGambar(semua: List<Wajah>, ciri: FloatArray?) {
        if (selesai) return
        petunjuk = masalahPosisi(semua) ?: Petunjuk.TAHAN
        if (petunjuk != Petunjuk.TAHAN || ciri == null) return
        pengumpul.tambah(semua.single().id, ciri)?.let {
            selesai = true
            simpan(it)
        }
    }

    private fun simpan(ciri: FloatArray) {
        val waktu = disetujui ?: return
        viewModelScope.launch {
            val orangLain = wajahRepository.semua().filter { it.idKaryawan != idKaryawan }
            val mirip = orangLain.any { kemiripan(ciri, it.ciri) >= BATAS_MIRIP }
            hasil = if (mirip) {
                "Wajah ini terlalu mirip dengan karyawan lain yang sudah terdaftar. Data tidak disimpan."
            } else {
                wajahRepository.simpan(idKaryawan, ciri, waktu)
                "Wajah $nama sudah terdaftar."
            }
        }
    }
}
