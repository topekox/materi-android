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
import com.google.firebase.FirebaseException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/** Isi file JPEG. */
class Foto(val data: ByteArray)

data class KeadaanFoto(
    val foto: Foto? = null,
    val sedangProses: Boolean = false,
    val pesan: String? = null
)

class FotoViewModel(
    private val akun: AkunRepository,
    private val repository: FotoRepository
) : ViewModel() {
    var keadaan by mutableStateOf(KeadaanFoto())
        private set

    private var pekerjaan: Job? = null

    init {
        viewModelScope.launch {
            akun.pengguna.map { it?.id }.distinctUntilChanged().collect { uid ->
                // Foto pengguna sebelumnya tidak boleh ikut tampil.
                pekerjaan?.cancel()
                keadaan = KeadaanFoto()
                if (uid != null) muat()
            }
        }
    }

    fun muat() = jalankan("Foto tidak bisa dimuat.") { uid ->
        KeadaanFoto(foto = repository.ambil(uid)?.let(::Foto))
    }

    /** [baca] menyiapkan fotonya, dan mengembalikan null kalau filenya tidak bisa dibuka. */
    fun ganti(baca: suspend () -> ByteArray?) = jalankan("Foto gagal diunggah.") { uid ->
        val jpeg = baca()
        if (jpeg == null) {
            keadaan.copy(pesan = "File itu tidak bisa dibuka sebagai foto.")
        } else {
            repository.unggah(uid, jpeg)
            KeadaanFoto(foto = Foto(jpeg))
        }
    }

    fun hapus() = jalankan("Foto gagal dihapus.") { uid ->
        repository.hapus(uid)
        KeadaanFoto()
    }

    private fun jalankan(pesanGagal: String, aksi: suspend (uid: String) -> KeadaanFoto) {
        val uid = akun.pengguna.value?.id ?: return
        if (keadaan.sedangProses) return

        keadaan = keadaan.copy(sedangProses = true, pesan = null)
        pekerjaan = viewModelScope.launch {
            val hasil = try {
                aksi(uid)
            } catch (e: FirebaseException) {
                Log.w("BukuTamu", pesanGagal, e)
                keadaan.copy(pesan = pesanGagal)
            }
            keadaan = hasil.copy(sedangProses = false)
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val aplikasi = this[APPLICATION_KEY] as AplikasiBukuTamu
                FotoViewModel(aplikasi.akunRepository, aplikasi.fotoRepository)
            }
        }
    }
}
