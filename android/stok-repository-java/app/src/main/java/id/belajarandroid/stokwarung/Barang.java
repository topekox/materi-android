package id.belajarandroid.stokwarung;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/** Kalau kategorinya dihapus, kategoriId menjadi null dan barangnya tetap ada. */
@Entity(
        tableName = "barang",
        foreignKeys = @ForeignKey(
                entity = Kategori.class,
                parentColumns = "id",
                childColumns = "kategoriId",
                onDelete = ForeignKey.SET_NULL),
        indices = @Index("kategoriId"))
public record Barang(
        @PrimaryKey(autoGenerate = true) long id,
        @NonNull String nama,
        int harga,
        int stok,
        @Nullable Long kategoriId) {

    public Barang denganKategori(@Nullable Long baru) {
        return new Barang(id, nama, harga, stok, baru);
    }
}
