package id.belajarandroid.absensi

import android.graphics.Bitmap
import android.os.SystemClock
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

sealed interface HasilWajah {
    data object TidakDikenali : HasilWajah
    data class Dikenali(val kehadiran: Kehadiran) : HasilWajah
    data class Tercatat(val pesan: String) : HasilWajah
}

@HiltViewModel
class AbsenWajahViewModel @Inject constructor(
    private val dao: AbsensiDao,
    private val wajahRepository: WajahRepository,
    private val pengenal: PengenalWajah
) : ViewModel() {
    private enum class Tahap { KEDIP, CIRI, SELESAI }

    // Dibaca juga dari thread kamera.
    @Volatile
    private var tahap = Tahap.KEDIP
    private var pemeriksa = PemeriksaKedip()
    private var pengumpul = PengumpulCiri(jumlah = 5)
    private var idBerkedip: Int? = null

    var petunjuk by mutableStateOf(Petunjuk.CARI)
        private set
    var hasil by mutableStateOf<HasilWajah?>(null)
        private set

    /** Selama menunggu kedipan, model tidak dijalankan supaya kedipan singkat tidak terlewat. */
    fun ambilCiri(gambar: Bitmap, wajah: Wajah): FloatArray? =
        if (tahap == Tahap.CIRI) wajah.titik?.let { pengenal.ciri(gambar, it) } else null

    fun saatGambar(semua: List<Wajah>, ciri: FloatArray?) {
        when (tahap) {
            Tahap.KEDIP -> {
                petunjuk = pemeriksa.periksa(semua, SystemClock.elapsedRealtime())
                if (petunjuk == Petunjuk.SELESAI) {
                    idBerkedip = semua.single().id
                    petunjuk = Petunjuk.TAHAN
                    tahap = Tahap.CIRI
                }
            }
            Tahap.CIRI -> {
                // Yang dikenali harus orang yang tadi berkedip.
                if (semua.singleOrNull()?.id != idBerkedip) return cobaLagi()
                petunjuk = masalahPosisi(semua) ?: Petunjuk.TAHAN
                if (petunjuk != Petunjuk.TAHAN || ciri == null) return
                pengumpul.tambah(idBerkedip, ciri)?.let {
                    tahap = Tahap.SELESAI
                    kenali(it)
                }
            }
            Tahap.SELESAI -> Unit
        }
    }

    fun cobaLagi() {
        pemeriksa = PemeriksaKedip()
        pengumpul = PengumpulCiri(jumlah = 5)
        petunjuk = Petunjuk.CARI
        hasil = null
        tahap = Tahap.KEDIP
    }

    private fun kenali(ciri: FloatArray) {
        viewModelScope.launch {
            val id = cocokkan(ciri, wajahRepository.semua())
            val hariIni = dao.hariIni(tanggalDari(System.currentTimeMillis())).first()
            hasil = hariIni.find { it.karyawan.id == id }?.let { HasilWajah.Dikenali(it) }
                ?: HasilWajah.TidakDikenali
        }
    }

    /** Baru dicatat setelah orangnya membenarkan namanya. */
    fun catat(kehadiran: Kehadiran) {
        val jenis = kehadiran.berikutnya ?: return
        viewModelScope.launch {
            val waktu = System.currentTimeMillis()
            val tercatat = dao.catat(kehadiran.karyawan.id, jenis, tanggalDari(waktu), waktu, Cara.WAJAH)
            hasil = HasilWajah.Tercatat(
                if (tercatat) {
                    "${kehadiran.karyawan.nama}, ${jenis.label.lowercase()} pukul ${teksJam(waktu)}"
                } else {
                    "Absen ini sudah tercatat sebelumnya."
                }
            )
        }
    }
}
