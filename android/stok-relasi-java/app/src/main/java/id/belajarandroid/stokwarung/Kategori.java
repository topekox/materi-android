package id.belajarandroid.stokwarung;

import androidx.annotation.NonNull;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/** Dua kategori tidak boleh bernama sama, dan "minuman" sama dengan "Minuman". */
@Entity(tableName = "kategori", indices = @Index(value = "nama", unique = true))
public record Kategori(
        @PrimaryKey(autoGenerate = true) long id,
        @NonNull @ColumnInfo(collate = ColumnInfo.NOCASE) String nama) {
}
