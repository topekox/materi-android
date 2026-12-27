package id.belajarandroid.bukutamu

import android.app.Application
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch

class AplikasiBukuTamu : Application() {
    /** Dibuat saat pertama kali dipakai, lalu dipakai bersama oleh seluruh aplikasi. */
    val akunRepository: AkunRepository by lazy { FirebaseAkunRepository() }
    val pesanRepository: PesanRepository by lazy { FirebasePesanRepository() }
    val pengumumanRepository: PengumumanRepository by lazy {
        FirebasePengumumanRepository(simpanan)
    }

    private val lingkup = MainScope()

    override fun onCreate() {
        super.onCreate()
        buatChannel()
    }

    fun sinkronkanPengumuman() {
        lingkup.launch { pengumumanRepository.sinkronkan() }
    }
}
