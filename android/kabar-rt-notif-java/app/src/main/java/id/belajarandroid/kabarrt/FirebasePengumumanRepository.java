package id.belajarandroid.kabarrt;

import android.content.SharedPreferences;
import android.util.Log;

import com.google.android.gms.tasks.Task;
import com.google.firebase.messaging.FirebaseMessaging;

public class FirebasePengumumanRepository implements PengumumanRepository {

    private static final String TOPIK = "kabar-rt";
    private static final String KUNCI = "pengumuman";

    private final SharedPreferences simpanan;
    private final FirebaseMessaging messaging;

    public FirebasePengumumanRepository(SharedPreferences simpanan, FirebaseMessaging messaging) {
        this.simpanan = simpanan;
        this.messaging = messaging;
    }

    @Override
    public boolean dipilih() {
        return simpanan.getBoolean(KUNCI, false);
    }

    @Override
    public void ubah(boolean dipilih) {
        simpanan.edit().putBoolean(KUNCI, dipilih).apply();
        // Tanpa internet, Firebase menyimpan permintaannya dan mencoba lagi nanti.
        if (dipilih) {
            catat(messaging.subscribeToTopic(TOPIK), "Berlangganan");
        } else {
            catat(messaging.unsubscribeFromTopic(TOPIK), "Berhenti berlangganan");
        }
    }

    @Override
    public void sinkronkan() {
        if (dipilih()) {
            catat(messaging.subscribeToTopic(TOPIK), "Berlangganan");
        }
    }

    private static void catat(Task<Void> tugas, String aksi) {
        tugas.addOnSuccessListener(kosong ->
                        Log.d("KabarRT", aksi + " topik " + TOPIK + " berhasil"))
                .addOnFailureListener(e ->
                        Log.w("KabarRT", aksi + " topik " + TOPIK + " gagal", e));
    }
}
