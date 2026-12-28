package id.belajarandroid.restoranjava;

import androidx.annotation.NonNull;
import androidx.room.Embedded;

/** Bukan tabel, melainkan menu beserta jumlahnya di keranjang. */
public record BarisMenu(@Embedded Hidangan hidangan, int jumlah, @NonNull String catatan) {

    long subtotal() {
        return hidangan.harga() * jumlah;
    }
}
