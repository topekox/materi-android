package id.belajarandroid.kabarrt;

import androidx.lifecycle.LiveData;

import com.google.android.gms.tasks.Task;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ServerValue;

import java.util.Map;

public class FirebaseKabarRepository implements KabarRepository {

    private static final int JUMLAH = 50;

    private final DatabaseReference akar;
    private final DatabaseReference alamatSambungan;

    public FirebaseKabarRepository(FirebaseDatabase database) {
        akar = database.getReference("kabar");
        alamatSambungan = database.getReference(".info/connected");
    }

    @Override
    public LiveData<KeadaanKabar> kabar() {
        return new KabarLiveData(akar.orderByKey().limitToLast(JUMLAH));
    }

    @Override
    public LiveData<Boolean> tersambung() {
        return new TersambungLiveData(alamatSambungan);
    }

    @Override
    public String idBaru() {
        return akar.push().getKey();
    }

    @Override
    public void simpan(String id, Pengguna penulis, String judul, String isi, boolean foto,
            Selesai selesai) {
        Map<String, Object> data = Map.of(
                "uid", penulis.id(),
                "nama", penulis.nama(),
                "judul", judul,
                "isi", isi,
                "waktu", ServerValue.TIMESTAMP,
                "foto", foto);
        teruskan(akar.child(id).setValue(data), selesai);
    }

    @Override
    public void hapus(Kabar kabar, Selesai selesai) {
        teruskan(akar.child(kabar.id()).removeValue(), selesai);
    }

    private static void teruskan(Task<Void> tugas, Selesai selesai) {
        BatasWaktu penerima = new BatasWaktu(selesai);
        tugas.addOnSuccessListener(kosong -> penerima.kabari(null))
                .addOnFailureListener(penerima::kabari);
    }
}
