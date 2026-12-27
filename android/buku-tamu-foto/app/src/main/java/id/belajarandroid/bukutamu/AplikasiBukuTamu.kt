package id.belajarandroid.bukutamu

import android.app.Application
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.storage.storage

/** Diteruskan ke komputer oleh perintah adb reverse. */
private const val KOMPUTER = "127.0.0.1"

class AplikasiBukuTamu : Application() {
    val akunRepository: AkunRepository by lazy { FirebaseAkunRepository() }
    val fotoRepository: FotoRepository by lazy { FirebaseFotoRepository() }

    override fun onCreate() {
        super.onCreate()
        // Versi rilis memakai Firebase sungguhan.
        if (BuildConfig.DEBUG) {
            Firebase.auth.useEmulator(KOMPUTER, 9099)
            Firebase.storage.useEmulator(KOMPUTER, 9199)
        }
    }
}
