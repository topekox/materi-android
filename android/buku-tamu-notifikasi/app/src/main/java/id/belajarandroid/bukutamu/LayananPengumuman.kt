package id.belajarandroid.bukutamu

import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class LayananPengumuman : FirebaseMessagingService() {
    /** HP ini terdaftar, atau pengenalnya berganti. */
    override fun onRegistered(installationId: String) {
        Log.d("BukuTamu", "Installation ID: $installationId")
        (application as AplikasiBukuTamu).sinkronkanPengumuman()
    }

    /** Hanya dipanggil saat aplikasinya sedang terbuka di layar. */
    override fun onMessageReceived(message: RemoteMessage) {
        val pengumuman = message.notification ?: return
        tampilkanPengumuman(
            id = message.messageId.hashCode(),
            judul = pengumuman.title,
            isi = pengumuman.body
        )
    }
}
