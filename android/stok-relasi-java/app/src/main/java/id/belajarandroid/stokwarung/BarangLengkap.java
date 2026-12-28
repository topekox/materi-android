package id.belajarandroid.stokwarung;

import androidx.annotation.Nullable;
import androidx.room.Embedded;
import androidx.room.Relation;

/** Bukan tabel, melainkan hasil gabungan barang dengan kategorinya. */
public record BarangLengkap(
        @Embedded Barang barang,
        @Nullable @Relation(parentColumn = "kategoriId", entityColumn = "id") Kategori kategori) {
}
