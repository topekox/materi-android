package id.belajarandroid.kabarrt;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GetTokenResult;
import com.google.firebase.auth.UserProfileChangeRequest;

public class FirebaseAkunRepository implements AkunRepository {

    private final FirebaseAuth auth;
    private final MutableLiveData<Pengguna> pengguna;
    private boolean sedangMendaftar;

    public FirebaseAkunRepository(FirebaseAuth auth) {
        this.auth = auth;
        pengguna = new MutableLiveData<>(bacaPengguna());
        // Dipanggil Firebase setiap kali ada yang masuk atau keluar.
        auth.addAuthStateListener(a -> {
            if (!sedangMendaftar) {
                pengguna.setValue(bacaPengguna());
            }
        });
    }

    @Override
    public LiveData<Pengguna> pengguna() {
        return pengguna;
    }

    @Override
    public void daftar(String nama, String email, String sandi, Selesai selesai) {
        // Akun yang baru dibuat belum punya nama, jadi jangan diumumkan dulu.
        sedangMendaftar = true;
        auth.createUserWithEmailAndPassword(email, sandi)
                .onSuccessTask(hasil -> simpanNama(hasil.getUser(), nama))
                .addOnCompleteListener(tugas -> {
                    sedangMendaftar = false;
                    pengguna.setValue(bacaPengguna());
                    selesai.kabari(tugas.getException());
                });
    }

    private Task<GetTokenResult> simpanNama(FirebaseUser akun, String nama) {
        UserProfileChangeRequest perubahan = new UserProfileChangeRequest.Builder()
                .setDisplayName(nama)
                .build();
        // Token lama belum memuat nama, padahal nanti diperiksa oleh Security Rules.
        return akun.updateProfile(perubahan).onSuccessTask(kosong -> akun.getIdToken(true));
    }

    @Override
    public void masuk(String email, String sandi, Selesai selesai) {
        auth.signInWithEmailAndPassword(email, sandi)
                .addOnSuccessListener(hasil -> selesai.kabari(null))
                .addOnFailureListener(selesai::kabari);
    }

    @Override
    public void kirimResetSandi(String email, Selesai selesai) {
        auth.sendPasswordResetEmail(email)
                .addOnSuccessListener(kosong -> selesai.kabari(null))
                .addOnFailureListener(selesai::kabari);
    }

    @Override
    public void keluar() {
        auth.signOut();
    }

    private Pengguna bacaPengguna() {
        FirebaseUser akun = auth.getCurrentUser();
        if (akun == null) {
            return null;
        }
        String nama = akun.getDisplayName();
        return new Pengguna(akun.getUid(), nama == null ? "" : nama, akun.getEmail());
    }
}
