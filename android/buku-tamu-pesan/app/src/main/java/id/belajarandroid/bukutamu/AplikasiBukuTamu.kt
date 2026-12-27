package id.belajarandroid.bukutamu

import android.app.Application

class AplikasiBukuTamu : Application() {
    /** Dibuat saat pertama kali dipakai, lalu dipakai bersama oleh seluruh aplikasi. */
    val akunRepository: AkunRepository by lazy { FirebaseAkunRepository() }
    val pesanRepository: PesanRepository by lazy { FirebasePesanRepository() }
}
