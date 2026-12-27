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
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

const val PANJANG_SANDI = 8

private val polaEmail = Regex("""\S+@\S+\.\S+""")

data class IsianAkun(
    val nama: String = "",
    val email: String = "",
    val sandi: String = "",
    val mendaftar: Boolean = false
) {
    val kesalahanNama: String?
        get() = if (mendaftar && nama.isBlank()) "Isi namamu" else null

    val kesalahanEmail: String?
        get() = if (polaEmail.matches(email.trim())) null else "Tulis email yang lengkap"

    val kesalahanSandi: String?
        get() = when {
            sandi.isEmpty() -> "Isi kata sandi"
            mendaftar && sandi.length < PANJANG_SANDI -> "Minimal $PANJANG_SANDI karakter"
            else -> null
        }

    val lengkap: Boolean
        get() = kesalahanNama == null && kesalahanEmail == null && kesalahanSandi == null
}

data class KeadaanAkun(
    val isian: IsianAkun = IsianAkun(),
    /** Kesalahan isian baru ditampilkan setelah tombolnya ditekan. */
    val sudahDikirim: Boolean = false,
    val sedangProses: Boolean = false,
    val pesan: String? = null
)

class AkunViewModel(private val repository: AkunRepository) : ViewModel() {
    val pengguna: StateFlow<Pengguna?> = repository.pengguna

    var keadaan by mutableStateOf(KeadaanAkun())
        private set

    fun ubahIsian(isian: IsianAkun) {
        keadaan = keadaan.copy(isian = isian, pesan = null)
    }

    fun gantiMode() {
        val isian = keadaan.isian
        keadaan = KeadaanAkun(isian = isian.copy(mendaftar = !isian.mendaftar))
    }

    fun kirim() {
        val isian = keadaan.isian
        keadaan = keadaan.copy(sudahDikirim = true)
        if (!isian.lengkap) return

        val email = isian.email.trim()
        jalankan {
            if (isian.mendaftar) {
                repository.daftar(isian.nama.trim(), email, isian.sandi)
            } else {
                repository.masuk(email, isian.sandi)
            }
            // Kata sandi tidak perlu disimpan lebih lama dari yang dibutuhkan.
            KeadaanAkun()
        }
    }

    fun lupaSandi() {
        val isian = keadaan.isian
        if (isian.kesalahanEmail != null) {
            keadaan = keadaan.copy(pesan = "Isi emailmu dulu, lalu ketuk Lupa kata sandi.")
            return
        }
        jalankan {
            repository.kirimResetSandi(isian.email.trim())
            keadaan.copy(pesan = "Kalau email itu terdaftar, petunjuknya sudah dikirim.")
        }
    }

    fun keluar() = repository.keluar()

    /** Menjalankan [aksi], lalu memakai hasilnya sebagai keadaan baru. */
    private fun jalankan(aksi: suspend () -> KeadaanAkun) {
        if (keadaan.sedangProses) return

        keadaan = keadaan.copy(sedangProses = true, pesan = null)
        viewModelScope.launch {
            val hasil = try {
                aksi()
            } catch (e: FirebaseException) {
                Log.w("BukuTamu", "Permintaan akun gagal", e)
                keadaan.copy(pesan = e.pesanAkun())
            }
            keadaan = hasil.copy(sedangProses = false)
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                AkunViewModel((this[APPLICATION_KEY] as AplikasiBukuTamu).akunRepository)
            }
        }
    }
}
