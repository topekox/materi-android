package id.belajarandroid.kabarrt;

import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageException;
import com.google.firebase.storage.StorageMetadata;
import com.google.firebase.storage.StorageReference;

import java.util.function.IntConsumer;

public class FirebaseFotoRepository implements FotoRepository {

    private static final long BATAS_TUNGGU = 10_000;

    private final FirebaseStorage storage;

    public FirebaseFotoRepository(FirebaseStorage storage) {
        this.storage = storage;
        // Bawaannya bisa menunggu sampai 10 menit kalau internetnya mati.
        storage.setMaxUploadRetryTimeMillis(BATAS_TUNGGU);
        storage.setMaxDownloadRetryTimeMillis(BATAS_TUNGGU);
        storage.setMaxOperationRetryTimeMillis(BATAS_TUNGGU);
    }

    /** Alamat foto milik satu kabar. Belum ada yang diunduh di sini. */
    public StorageReference alamat(String uid, String idKabar) {
        return storage.getReference().child("foto/" + uid + "/" + idKabar + ".jpg");
    }

    @Override
    public void unggah(String uid, String idKabar, byte[] jpeg, IntConsumer saatMaju,
            Selesai selesai) {
        StorageMetadata keterangan = new StorageMetadata.Builder()
                .setContentType("image/jpeg")
                .build();
        alamat(uid, idKabar).putBytes(jpeg, keterangan)
                .addOnProgressListener(maju -> saatMaju.accept(
                        (int) (100 * maju.getBytesTransferred() / jpeg.length)))
                .addOnSuccessListener(hasil -> selesai.kabari(null))
                .addOnFailureListener(selesai::kabari);
    }

    @Override
    public void hapus(String uid, String idKabar, Selesai selesai) {
        alamat(uid, idKabar).delete()
                .addOnSuccessListener(kosong -> selesai.kabari(null))
                .addOnFailureListener(e -> selesai.kabari(sudahTidakAda(e) ? null : e));
    }

    private static boolean sudahTidakAda(Exception e) {
        return e instanceof StorageException salah
                && salah.getErrorCode() == StorageException.ERROR_OBJECT_NOT_FOUND;
    }
}
