package id.belajarandroid.restoranjava;

import androidx.annotation.Keep;
import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/** Satu menu. Bentuknya sama dengan JSON dari server, sekaligus menjadi tabel di Room. */
@Keep
@Entity(tableName = "menu")
public record Hidangan(
        @PrimaryKey int id,
        @NonNull String nama,
        @NonNull String deskripsi,
        @NonNull String kategori,
        long harga,
        @NonNull String gambar,
        boolean tersedia) {
}
