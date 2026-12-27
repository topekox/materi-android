package id.belajarandroid.kuis

import android.util.Log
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
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

sealed interface KeadaanPeringkat {
    data object Memuat : KeadaanPeringkat
    data class Ada(val daftar: List<Skor>) : KeadaanPeringkat
    data object Gagal : KeadaanPeringkat
}

@OptIn(ExperimentalCoroutinesApi::class)
class PeringkatViewModel(
    akun: AkunRepository,
    private val repository: KuisRepository
) : ViewModel() {
    private val percobaan = MutableStateFlow(0)

    /** Setiap kali penggunanya berganti, daftarnya dibaca ulang dari awal. */
    val keadaan: StateFlow<KeadaanPeringkat> =
        combine(akun.pengguna, percobaan) { pengguna, _ -> pengguna?.id }
            .flatMapLatest { if (it == null) flowOf(KeadaanPeringkat.Memuat) else baca() }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5_000),
                KeadaanPeringkat.Memuat
            )

    fun cobaLagi() {
        percobaan.value++
    }

    private fun baca(): Flow<KeadaanPeringkat> = flow {
        emit(KeadaanPeringkat.Memuat)
        emitAll(repository.peringkat.map { KeadaanPeringkat.Ada(it) })
    }.catch { e ->
        if (e !is KuisException) throw e
        Log.w("GameKuis", "Peringkat tidak bisa dibaca", e)
        emit(KeadaanPeringkat.Gagal)
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val aplikasi = this[APPLICATION_KEY] as AplikasiKuis
                PeringkatViewModel(aplikasi.akunRepository, aplikasi.kuisRepository)
            }
        }
    }
}
