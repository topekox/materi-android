package id.belajarandroid.bukuutang;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/** {@code jatuhTempo} adalah nomor hari (lihat {@link Tanggal}), atau null kalau tidak diingatkan. */
@Entity(tableName = "orang", indices = @Index(value = "nama", unique = true))
public record Orang(
        @PrimaryKey(autoGenerate = true) long id,
        @NonNull @ColumnInfo(collate = ColumnInfo.NOCASE) String nama,
        @Nullable Long jatuhTempo) {
}
