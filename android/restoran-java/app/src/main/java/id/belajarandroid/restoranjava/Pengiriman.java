package id.belajarandroid.restoranjava;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

/** Pesanan yang nasibnya belum jelas. Selama baris ini ada, isi keranjang dikunci. */
@Entity(tableName = "pengiriman")
public record Pengiriman(@PrimaryKey int id, @NonNull String idPermintaan, int meja) {
}
