package id.belajarandroid.restoranjava;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "keranjang")
public record ItemKeranjang(@PrimaryKey int menuId, int jumlah, @NonNull String catatan) {
}
