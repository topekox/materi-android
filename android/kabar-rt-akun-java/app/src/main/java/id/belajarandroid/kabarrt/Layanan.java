package id.belajarandroid.kabarrt;

import com.google.firebase.auth.FirebaseAuth;

/** Menyediakan satu repository yang dipakai bersama oleh seluruh aplikasi. */
public final class Layanan {

    /** Diteruskan ke komputer oleh perintah adb reverse. */
    private static final String KOMPUTER = "127.0.0.1";

    private static AkunRepository akun;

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
}
