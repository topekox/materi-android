package id.belajarandroid.bukutamu

import com.google.firebase.Firebase
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.auth.userProfileChangeRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await

data class Pengguna(val id: String, val nama: String, val email: String)

interface AkunRepository {
    /** null berarti belum ada yang masuk. */
    val pengguna: StateFlow<Pengguna?>

    suspend fun daftar(nama: String, email: String, sandi: String)
    suspend fun masuk(email: String, sandi: String)
    suspend fun kirimResetSandi(email: String)
    fun keluar()

    /** Memastikan yang memegang HP adalah pemilik akunnya. */
    suspend fun periksaSandi(sandi: String)
    suspend fun hapusAkun()
}

class FirebaseAkunRepository(private val auth: FirebaseAuth = Firebase.auth) : AkunRepository {
    private val _pengguna = MutableStateFlow(auth.currentUser?.jadiPengguna())
    override val pengguna: StateFlow<Pengguna?> = _pengguna.asStateFlow()

    init {
        // Dipanggil Firebase setiap kali ada yang masuk atau keluar.
        auth.addAuthStateListener { _pengguna.value = it.currentUser?.jadiPengguna() }
    }

    override suspend fun daftar(nama: String, email: String, sandi: String) {
        val akun = auth.createUserWithEmailAndPassword(email, sandi).await().user ?: return
        akun.updateProfile(userProfileChangeRequest { displayName = nama }).await()
        // Token lama belum memuat nama, padahal Security Rules memeriksanya.
        akun.getIdToken(true).await()
        // Perubahan nama tidak memanggil listener di atas, jadi diperbarui sendiri.
        _pengguna.value = akun.jadiPengguna()
    }

    override suspend fun masuk(email: String, sandi: String) {
        auth.signInWithEmailAndPassword(email, sandi).await()
    }

    override suspend fun kirimResetSandi(email: String) {
        auth.sendPasswordResetEmail(email).await()
    }

    override fun keluar() = auth.signOut()

    override suspend fun periksaSandi(sandi: String) {
        val akun = auth.currentUser ?: return
        val bukti = EmailAuthProvider.getCredential(akun.email.orEmpty(), sandi)
        akun.reauthenticate(bukti).await()
    }

    override suspend fun hapusAkun() {
        auth.currentUser?.delete()?.await()
    }
}

private fun FirebaseUser.jadiPengguna() = Pengguna(
    id = uid,
    nama = displayName.orEmpty(),
    email = email.orEmpty()
)
