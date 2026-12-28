package id.belajarandroid.stokwarung;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/** Satu objek adalah satu baris di tabel barang. Id 0 berarti belum tersimpan. */
@Entity(tableName = "barang")
public record Barang(
        @PrimaryKey(autoGenerate = true) long id,
        @NonNull String nama,
        int harga,
        int stok) {
}
