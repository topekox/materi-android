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
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.database.DatabaseException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

/** Tanpa batas ini, Realtime Database menunggu sambungan selamanya. */
const val BATAS_TUNGGU = 10_000L

data class KeadaanHapus(
    val terbuka: Boolean = false,
    val sedangProses: Boolean = false,
    val pesan: String? = null
)

class ProfilViewModel(
    private val akun: AkunRepository,
    private val pesan: PesanRepository,
    private val pengumuman: PengumumanRepository
) : ViewModel() {
    var hapus by mutableStateOf(KeadaanHapus())
        private set

    fun bukaDialog() {
        hapus = KeadaanHapus(terbuka = true)
    }

    fun tutupDialog() {
        if (!hapus.sedangProses) hapus = KeadaanHapus()
    }

    fun hapusAkun(sandi: String) {
        val pengguna = akun.pengguna.value ?: return
        if (hapus.sedangProses) return

        hapus = KeadaanHapus(terbuka = true, sedangProses = true)
        viewModelScope.launch {
            hapus = try {
                akun.periksaSandi(sandi)
                // Pesan lebih dulu: setelah akunnya hilang, rules menolak penghapusan.
                withTimeout(BATAS_TUNGGU) { pesan.hapusSemuaMilik(pengguna.id) }
                pengumuman.ubah(false)
                akun.hapusAkun()
                KeadaanHapus()
            } catch (e: FirebaseAuthInvalidCredentialsException) {
                gagal("Kata sandi salah.", e)
            } catch (e: FirebaseException) {
                gagal(e.pesanAkun(), e)
            } catch (e: TimeoutCancellationException) {
                gagal("Tidak bisa terhubung. Periksa internet.", e)
            } catch (e: DatabaseException) {
                gagal("Pesanmu gagal dihapus. Coba lagi.", e)
            }
        }
    }

    private fun gagal(pesan: String, e: Exception): KeadaanHapus {
        Log.w("BukuTamu", "Akun gagal dihapus", e)
        return KeadaanHapus(terbuka = true, pesan = pesan)
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val aplikasi = this[APPLICATION_KEY] as AplikasiBukuTamu
                ProfilViewModel(
                    aplikasi.akunRepository,
                    aplikasi.pesanRepository,
                    aplikasi.pengumumanRepository
                )
            }
        }
    }
}
