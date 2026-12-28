package id.belajarandroid.bukuutang;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

/** Jumlah positif berarti berutang, dan negatif berarti membayar. Sisa utang adalah penjumlahannya. */
@Entity(
        tableName = "transaksi",
        foreignKeys = @ForeignKey(
                entity = Orang.class,
                parentColumns = "id",
                childColumns = "orangId",
                onDelete = ForeignKey.CASCADE),
        indices = @Index("orangId"))
public record Transaksi(
        @PrimaryKey(autoGenerate = true) long id,
        long orangId,
        long jumlah,
        @NonNull String keterangan,
        long waktu) {
}
