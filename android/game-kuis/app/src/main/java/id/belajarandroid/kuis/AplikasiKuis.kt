package id.belajarandroid.kuis

import android.app.Application
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.database.database

/** Diteruskan ke komputer oleh perintah adb reverse. */
private const val KOMPUTER = "127.0.0.1"

/** Rules di emulator hanya berlaku untuk database milik proyek demo. */
private const val DATABASE_EMULATOR = "http://$KOMPUTER:9000?ns=demo-game-kuis-default-rtdb"

class AplikasiKuis : Application() {
    /** Dibuat saat pertama kali dipakai, lalu dipakai bersama oleh seluruh aplikasi. */
    val akunRepository: AkunRepository by lazy { FirebaseAkunRepository() }
    val kuisRepository: KuisRepository by lazy {
        FirebaseKuisRepository(
            if (BuildConfig.PAKAI_EMULATOR) {
                Firebase.database(DATABASE_EMULATOR)
            } else {
                Firebase.database
            }
        )
    }

    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.PAKAI_EMULATOR) Firebase.auth.useEmulator(KOMPUTER, 9099)
    }
}
