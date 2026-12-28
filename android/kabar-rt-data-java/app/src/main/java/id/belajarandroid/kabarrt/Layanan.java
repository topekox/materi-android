package id.belajarandroid.kabarrt;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.FirebaseDatabase;

/** Menyediakan satu repository yang dipakai bersama oleh seluruh aplikasi. */
public final class Layanan {

    /** Diteruskan ke komputer oleh perintah adb reverse. */
    private static final String KOMPUTER = "127.0.0.1";

    /** Rules di emulator hanya berlaku untuk database milik proyek demo. */
    private static final String DATABASE_EMULATOR =
            "http://" + KOMPUTER + ":9000?ns=demo-kabar-rt-default-rtdb";

    private static AkunRepository akun;
    private static KabarRepository kabar;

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
}
