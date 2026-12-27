package id.belajarandroid.kuis

import android.os.SystemClock
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

const val WAKTU_PER_SOAL = DETIK_PER_SOAL * 1_000L

private const val JEDA_TIMER = 100L

/** Dibulatkan ke atas, supaya angka 0 baru tampil saat waktunya benar-benar habis. */
fun keDetik(milidetik: Long): Int = ((milidetik + 999) / 1_000).toInt()

sealed interface KeadaanKuis {
    data object Memuat : KeadaanKuis
    data class Gagal(val pesan: String) : KeadaanKuis
    data class Bermain(val permainan: Permainan) : KeadaanKuis
    data class Selesai(val permainan: Permainan, val penyimpanan: Penyimpanan) : KeadaanKuis
}

sealed interface Penyimpanan {
    data object Berjalan : Penyimpanan
    data class Berhasil(val terbaik: Int) : Penyimpanan
    data object Gagal : Penyimpanan
}

class KuisViewModel(
    private val akun: AkunRepository,
    private val repository: KuisRepository,
    private val jam: Jam
) : ViewModel() {
    var keadaan by mutableStateOf<KeadaanKuis>(KeadaanKuis.Memuat)
        private set

    /** Terpisah dari [keadaan], supaya hanya bagian timer yang digambar ulang. */
    var sisaWaktu by mutableLongStateOf(WAKTU_PER_SOAL)
        private set

    private var batas = 0L
    private var timer: Job? = null
    private var pemuatan: Job? = null

    init {
        mulai()
    }

    fun mulai() {
        // Ketukan ganda tidak boleh menjalankan dua ronde sekaligus.
        pemuatan?.cancel()
        timer?.cancel()
        keadaan = KeadaanKuis.Memuat
        pemuatan = viewModelScope.launch {
            keadaan = try {
                val soal = repository.ambilSoal().acak(JUMLAH_SOAL)
                if (soal.isEmpty()) {
                    KeadaanKuis.Gagal("Belum ada soal.")
                } else {
                    KeadaanKuis.Bermain(Permainan(soal))
                }
            } catch (e: KuisException) {
                Log.w("GameKuis", "Soal tidak bisa dibaca", e)
                KeadaanKuis.Gagal("Soal tidak bisa dibaca. Periksa internet.")
            }
            if (keadaan is KeadaanKuis.Bermain) jalankanTimer()
        }
    }

    fun jawab(pilihan: Int) {
        val sisa = batas - jam.sekarang()
        // Ketukan di saat terakhir bisa datang sebelum timer sempat memeriksa.
        if (sisa > 0) catat(pilihan, sisa) else catat(null, 0)
    }

    fun lanjut() {
        val permainan = (keadaan as? KeadaanKuis.Bermain)?.permainan?.lanjut() ?: return
        if (permainan.selesai) {
            simpan(permainan)
        } else if (permainan.jawabanSekarang == null && timer?.isActive != true) {
            keadaan = KeadaanKuis.Bermain(permainan)
            jalankanTimer()
        }
    }

    fun cobaSimpanLagi() {
        val selesai = keadaan as? KeadaanKuis.Selesai ?: return
        if (selesai.penyimpanan == Penyimpanan.Gagal) simpan(selesai.permainan)
    }

    private fun jalankanTimer() {
        batas = jam.sekarang() + WAKTU_PER_SOAL
        sisaWaktu = WAKTU_PER_SOAL
        timer = viewModelScope.launch {
            while (sisaWaktu > 0) {
                delay(JEDA_TIMER)
                // Dihitung dari jam, bukan dikurangi 100, karena delay bisa molor.
                sisaWaktu = (batas - jam.sekarang()).coerceAtLeast(0)
            }
            catat(null, 0)
        }
    }

    private fun catat(pilihan: Int?, sisa: Long) {
        val permainan = (keadaan as? KeadaanKuis.Bermain)?.permainan ?: return
        sisaWaktu = sisa
        keadaan = KeadaanKuis.Bermain(permainan.jawab(pilihan, keDetik(sisa)))
        timer?.cancel()
    }

    private fun simpan(permainan: Permainan) {
        val pemain = akun.pengguna.value ?: return
        keadaan = KeadaanKuis.Selesai(permainan, Penyimpanan.Berjalan)
        viewModelScope.launch {
            val hasil = try {
                Penyimpanan.Berhasil(repository.simpanSkor(pemain, permainan.skor))
            } catch (e: KuisException) {
                Log.w("GameKuis", "Skor gagal disimpan", e)
                Penyimpanan.Gagal
            }
            // Pemain mungkin sudah memulai ronde baru selagi skornya disimpan.
            if ((keadaan as? KeadaanKuis.Selesai)?.permainan == permainan) {
                keadaan = KeadaanKuis.Selesai(permainan, hasil)
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val aplikasi = this[APPLICATION_KEY] as AplikasiKuis
                KuisViewModel(
                    akun = aplikasi.akunRepository,
                    repository = aplikasi.kuisRepository,
                    // Tidak ikut berubah kalau pengguna mengganti jam HP.
                    jam = { SystemClock.elapsedRealtime() }
                )
            }
        }
    }
}
