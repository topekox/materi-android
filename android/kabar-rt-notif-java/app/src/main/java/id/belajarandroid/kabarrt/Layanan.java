package id.belajarandroid.kabarrt;

import android.content.Context;

import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.storage.FirebaseStorage;

/** Menyediakan satu repository yang dipakai bersama oleh seluruh aplikasi. */
public final class Layanan {

    /** Diteruskan ke komputer oleh perintah adb reverse. */
    private static final String KOMPUTER = "127.0.0.1";

    /** Rules di emulator hanya berlaku untuk database milik proyek demo. */
    private static final String DATABASE_EMULATOR =
            "http://" + KOMPUTER + ":9000?ns=demo-kabar-rt-default-rtdb";

    private static AkunRepository akun;
    private static KabarRepository kabar;
    private static FirebaseFotoRepository foto;
    private static PengecilFoto pengecil;
    private static PengumumanRepository pengumuman;

    private Layanan() {
    }

    public static AkunRepository akun() {
        if (akun == null) {
            FirebaseAuth auth = FirebaseAuth.getInstance();
            if (BuildConfig.PAKAI_EMULATOR) {
                auth.useEmulator(KOMPUTER, 9099);
            }
            akun = new FirebaseAkunRepository(auth);
        }
        return akun;
    }

    public static KabarRepository kabar() {
        if (kabar == null) {
            // Akun disiapkan lebih dulu, supaya database memakai pengguna dari server yang sama.
            akun();
            kabar = new FirebaseKabarRepository(BuildConfig.PAKAI_EMULATOR
                    ? FirebaseDatabase.getInstance(DATABASE_EMULATOR)
                    : FirebaseDatabase.getInstance());
        }
        return kabar;
    }

    public static FirebaseFotoRepository foto() {
        if (foto == null) {
            akun();
            FirebaseStorage storage = FirebaseStorage.getInstance();
            if (BuildConfig.PAKAI_EMULATOR) {
                storage.useEmulator(KOMPUTER, 9199);
            }
            foto = new FirebaseFotoRepository(storage);
        }
        return foto;
    }

    public static PengecilFoto pengecil() {
        if (pengecil == null) {
            pengecil = new PengecilFotoAndroid(context().getContentResolver());
        }
        return pengecil;
    }

    public static PengumumanRepository pengumuman() {
        if (pengumuman == null) {
            pengumuman = new FirebasePengumumanRepository(
                    context().getSharedPreferences("pengaturan", Context.MODE_PRIVATE),
                    FirebaseMessaging.getInstance());
        }
        return pengumuman;
    }

    private static Context context() {
        return FirebaseApp.getInstance().getApplicationContext();
    }
}
