package id.belajarandroid.restoranjava;

import androidx.annotation.Keep;
import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.util.List;

/** Jawaban server untuk sebuah pesanan. Total dan harganya dihitung oleh server. */
@Keep
@Entity(tableName = "pesanan")
public record Pesanan(
        @PrimaryKey @NonNull String id,
        int nomor,
        int meja,
        @NonNull List<Item> item,
        long total,
        @NonNull Status status,
        long dibuat) {

    @Keep
    public record Item(int menuId, String nama, long harga, int jumlah, String catatan) {
    }
}
