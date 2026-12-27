package id.belajarandroid.bukutamu

import android.app.Application
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.database.database
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch

/** Diteruskan ke komputer oleh perintah adb reverse. */
private const val KOMPUTER = "127.0.0.1"

/** Rules di emulator hanya berlaku untuk database milik proyek demo. */
private const val DATABASE_EMULATOR = "http://$KOMPUTER:9000?ns=demo-buku-tamu-default-rtdb"

class AplikasiBukuTamu : Application() {
    /** Dibuat saat pertama kali dipakai, lalu dipakai bersama oleh seluruh aplikasi. */
    val akunRepository: AkunRepository by lazy { FirebaseAkunRepository() }
    val pesanRepository: PesanRepository by lazy {
        FirebasePesanRepository(
            if (BuildConfig.PAKAI_EMULATOR) {
                Firebase.database(DATABASE_EMULATOR)
            } else {
                Firebase.database
            }
        )
    }
    val pengumumanRepository: PengumumanRepository by lazy {
        FirebasePengumumanRepository(simpanan)
    }

    private val lingkup = MainScope()

    override fun onCreate() {
        super.onCreate()
        buatChannel()
        if (BuildConfig.PAKAI_EMULATOR) Firebase.auth.useEmulator(KOMPUTER, 9099)
    }

    fun sinkronkanPengumuman() {
        lingkup.launch { pengumumanRepository.sinkronkan() }
    }
}
