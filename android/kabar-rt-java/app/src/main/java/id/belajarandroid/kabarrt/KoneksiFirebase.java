package id.belajarandroid.kabarrt;

import com.google.firebase.FirebaseApp;
import com.google.firebase.installations.FirebaseInstallations;

public final class KoneksiFirebase {

    private KoneksiFirebase() {
    }

    /** Dibaca dari google-services.json, jadi hasilnya ada walaupun internet mati. */
    public static String idProyek() {
        return FirebaseApp.getInstance().getOptions().getProjectId();
    }

    /** Meminta tanda pengenal baru, supaya aplikasi benar-benar menghubungi server. */
    public static void periksa(Selesai selesai) {
        FirebaseInstallations.getInstance().getToken(true)
                .addOnSuccessListener(token -> selesai.kabari(null))
                .addOnFailureListener(selesai::kabari);
    }
}
