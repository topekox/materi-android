package id.belajarandroid.cuaca

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface KeadaanCuaca {
    /** Belum ada data, dan sedang diambil. */
    data object Memuat : KeadaanCuaca

    /** Belum ada data, dan pengambilannya gagal. */
    data class Gagal(val masalah: Masalah) : KeadaanCuaca

    /** Ada data. Mungkin sedang disegarkan, mungkin penyegarannya baru saja gagal. */
    data class Berhasil(
        val daftar: List<Cuaca>,
        val menyegarkan: Boolean = false,
        val pesan: String? = null
    ) : KeadaanCuaca
}

private data class Proses(val berjalan: Boolean = false, val masalah: Masalah? = null)

class CuacaViewModel(private val repository: CuacaRepository) : ViewModel() {
    private val proses = MutableStateFlow(Proses())
    private var pekerjaan: Job? = null

    val keadaan: StateFlow<KeadaanCuaca> =
        combine(repository.cuaca, proses) { daftar, proses ->
            when {
                daftar.isNotEmpty() -> KeadaanCuaca.Berhasil(
                    daftar = daftar,
                    menyegarkan = proses.berjalan,
                    pesan = proses.masalah?.pesan
                )
                proses.masalah != null -> KeadaanCuaca.Gagal(proses.masalah)
                else -> KeadaanCuaca.Memuat
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), KeadaanCuaca.Memuat)

    fun segarkan(paksa: Boolean) {
        // Ketukan berulang tidak membuat permintaan ganda.
        if (pekerjaan?.isActive == true) return

        pekerjaan = viewModelScope.launch {
            proses.value = Proses(berjalan = true)
            val masalah = try {
                repository.segarkan(paksa)
                null
            } catch (e: Exception) {
                val dikenal = e.jadiMasalah() ?: throw e
                Log.w("Cuaca", dikenal.pesan, e)
                dikenal
            }
            proses.value = Proses(masalah = masalah)
        }
    }

    fun pesanSelesai() = proses.update { it.copy(masalah = null) }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                CuacaViewModel((this[APPLICATION_KEY] as AplikasiCuacaKota).repository)
            }
        }
    }
}
