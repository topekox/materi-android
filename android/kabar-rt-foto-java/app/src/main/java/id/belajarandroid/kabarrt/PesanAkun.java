package id.belajarandroid.kabarrt;

import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.FirebaseTooManyRequestsException;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;

/** Mengubah kesalahan Firebase menjadi teks yang bisa dipahami pengguna. */
final class PesanAkun {

    private PesanAkun() {
    }

    static int untuk(Exception kesalahan) {
        if (kesalahan instanceof FirebaseNetworkException) {
            return R.string.tidak_terhubung;
        }
        if (kesalahan instanceof FirebaseTooManyRequestsException) {
            return R.string.terlalu_sering;
        }
        // Harus diperiksa sebelum InvalidCredentials, karena merupakan turunannya.
        if (kesalahan instanceof FirebaseAuthWeakPasswordException) {
            return R.string.sandi_lemah;
        }
        if (kesalahan instanceof FirebaseAuthUserCollisionException) {
            return R.string.sudah_terdaftar;
        }
        if (kesalahan instanceof FirebaseAuthInvalidCredentialsException
                || kesalahan instanceof FirebaseAuthInvalidUserException) {
            return R.string.salah_sandi;
        }
        return R.string.gagal_umum;
    }
}
