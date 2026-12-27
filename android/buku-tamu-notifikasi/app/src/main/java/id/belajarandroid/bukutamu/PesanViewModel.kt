package id.belajarandroid.bukutamu

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.google.firebase.database.DatabaseException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.transformLatest
import kotlinx.coroutines.launch

const val PANJANG_PESAN = 300

private const val JEDA_TERPUTUS = 3_000L

sealed interface KeadaanPesan {
    data object Memuat : KeadaanPesan
    data class Ada(val daftar: List<Pesan>) : KeadaanPesan
    data object Gagal : KeadaanPesan
}

@OptIn(ExperimentalCoroutinesApi::class)
class PesanViewModel(
    private val akun: AkunRepository,
    private val repository: PesanRepository
) : ViewModel() {
    private val percobaan = MutableStateFlow(0)

    /** Setiap kali penggunanya berganti, daftarnya dibaca ulang dari awal. */
    val keadaan: StateFlow<KeadaanPesan> = combine(akun.pengguna, percobaan) { p, _ -> p?.id }
        .flatMapLatest { uid -> if (uid == null) flow { emit(KeadaanPesan.Memuat) } else baca() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), KeadaanPesan.Memuat)

    /** Baru dianggap terputus setelah beberapa detik, supaya tulisannya tidak berkedip. */
    val tersambung: StateFlow<Boolean> = repository.tersambung
        .transformLatest { ya ->
            if (!ya) delay(JEDA_TERPUTUS)
            emit(ya)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), true)

    var tulisan by mutableStateOf("")
        private set

    var info by mutableStateOf<String?>(null)
        private set

    init {
        viewModelScope.launch {
            akun.pengguna.collect { if (it == null) tulisan = "" }
        }
    }

    fun ubahTulisan(baru: String) {
        if (baru.length <= PANJANG_PESAN) tulisan = baru
    }

    fun kirim() {
        val penulis = akun.pengguna.value ?: return
        val isi = tulisan.trim()
        if (isi.isEmpty()) return

        tulisan = ""
        jalankan("Pesan gagal dikirim.", saatGagal = { if (tulisan.isEmpty()) tulisan = isi }) {
            repository.kirim(penulis, isi)
        }
    }

    fun hapus(pesan: Pesan) = jalankan("Pesan gagal dihapus.") { repository.hapus(pesan.id) }

    fun cobaLagi() {
        percobaan.value++
    }

    fun infoSudahTampil() {
        info = null
    }

    private fun baca(): Flow<KeadaanPesan> = flow {
        emit(KeadaanPesan.Memuat)
        emitAll(repository.pesan.map { KeadaanPesan.Ada(it) })
    }.catch { e ->
        if (e !is DatabaseException) throw e
        Log.w("BukuTamu", "Pesan tidak bisa dibaca", e)
        emit(KeadaanPesan.Gagal)
    }

    private fun jalankan(
        pesanGagal: String,
        saatGagal: () -> Unit = {},
        aksi: suspend () -> Unit
    ) {
        viewModelScope.launch {
            try {
                aksi()
            } catch (e: DatabaseException) {
                Log.w("BukuTamu", pesanGagal, e)
                saatGagal()
                info = pesanGagal
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val aplikasi = this[APPLICATION_KEY] as AplikasiBukuTamu
                PesanViewModel(aplikasi.akunRepository, aplikasi.pesanRepository)
            }
        }
    }
}
