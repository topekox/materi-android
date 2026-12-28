package id.belajarandroid.kabarrt;

import android.util.Log;

import androidx.annotation.NonNull;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

public class LayananPengumuman extends FirebaseMessagingService {

    /** HP ini terdaftar, atau tanda pengenalnya berganti. */
    @Override
    public void onRegistered(@NonNull String installationId) {
        Log.d("KabarRT", "Installation ID: " + installationId);
        Layanan.pengumuman().sinkronkan();
    }

    /** Untuk pesan dari konsol, hanya dipanggil saat aplikasinya terbuka di layar. */
    @Override
    public void onMessageReceived(@NonNull RemoteMessage pesan) {
        RemoteMessage.Notification pengumuman = pesan.getNotification();
        if (pengumuman != null) {
            Pemberitahuan.tampilkan(this, String.valueOf(pesan.getMessageId()).hashCode(),
                    pengumuman.getTitle(), pengumuman.getBody());
        }
    }
}
