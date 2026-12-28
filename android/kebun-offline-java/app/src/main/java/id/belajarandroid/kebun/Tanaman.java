package id.belajarandroid.kebun;

import androidx.annotation.Keep;
import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/** Dipakai untuk membaca JSON, sekaligus menjadi tabel di Room. Id-nya selalu dari server. */
@Keep
@Entity(tableName = "tanaman")
public record Tanaman(
        @PrimaryKey long id,
        @NonNull String nama,
        int jarakSiram,
        @NonNull String catatan,
        @NonNull String gambar) {
}
