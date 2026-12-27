package id.belajarandroid.bukutamu

import com.google.firebase.FirebaseException
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import org.junit.Assert.assertEquals
import org.junit.Test

class KesalahanAkunTest {
    @Test
    fun setiapKesalahanPunyaPesan() {
        val salah = "Email atau kata sandi salah."
        val daftar = listOf(
            FirebaseNetworkException("x") to "Tidak bisa terhubung. Periksa internet.",
            FirebaseAuthUserCollisionException("x", "x") to
                "Email ini sudah terdaftar. Coba masuk.",
            FirebaseAuthWeakPasswordException("x", "x", "x") to
                "Kata sandi terlalu lemah. Buat yang lebih panjang.",
            FirebaseAuthInvalidCredentialsException("x", "x") to salah,
            FirebaseAuthInvalidUserException("x", "x") to salah,
            FirebaseException("x") to "Terjadi kesalahan. Coba lagi."
        )
        for ((kesalahan, pesan) in daftar) assertEquals(pesan, kesalahan.pesanAkun())
    }
}
