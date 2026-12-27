package id.belajarandroid.bukutamu

import com.google.firebase.Firebase
import com.google.firebase.app
import com.google.firebase.installations.installations
import kotlinx.coroutines.tasks.await

/** ID proyek yang dibaca dari google-services.json. */
fun idProyekFirebase(): String = Firebase.app.options.projectId ?: "Tidak ditemukan"

/** Mendaftarkan pemasangan aplikasi ini ke server Firebase. Gagal kalau server tidak menjawab. */
suspend fun hubungiFirebase() {
    Firebase.installations.getToken(true).await()
}
