package id.belajarandroid.kabarrt;

import androidx.annotation.Nullable;

import com.google.firebase.database.DataSnapshot;

public record Kabar(
        String id, String uid, String nama, String judul, String isi, long waktu,
        boolean foto) {

    /** Hasilnya null kalau datanya tidak lengkap, supaya satu data rusak tidak merusak daftar. */
    @Nullable
    static Kabar dari(DataSnapshot data) {
        if (data.child("uid").getValue() instanceof String uid
                && data.child("nama").getValue() instanceof String nama
                && data.child("judul").getValue() instanceof String judul
                && data.child("isi").getValue() instanceof String isi
                && data.child("waktu").getValue() instanceof Long waktu) {
            // Kabar lama belum punya isian ini, jadi dianggap tanpa foto.
            boolean foto = Boolean.TRUE.equals(data.child("foto").getValue());
            return new Kabar(data.getKey(), uid, nama, judul, isi, waktu, foto);
        }
        return null;
    }
}
