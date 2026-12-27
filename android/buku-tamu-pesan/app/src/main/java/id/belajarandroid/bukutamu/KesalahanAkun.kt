package id.belajarandroid.bukutamu

import com.google.firebase.FirebaseException
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException

/** Urutannya penting: WeakPassword adalah turunan dari InvalidCredentials. */
fun FirebaseException.pesanAkun(): String = when (this) {
    is FirebaseNetworkException -> "Tidak bisa terhubung. Periksa internet."
    is FirebaseTooManyRequestsException -> "Terlalu banyak percobaan. Tunggu sebentar."
    is FirebaseAuthWeakPasswordException -> "Kata sandi terlalu lemah. Buat yang lebih panjang."
    is FirebaseAuthUserCollisionException -> "Email ini sudah terdaftar. Coba masuk."
    is FirebaseAuthInvalidCredentialsException,
    is FirebaseAuthInvalidUserException -> "Email atau kata sandi salah."
    else -> "Terjadi kesalahan. Coba lagi."
}
