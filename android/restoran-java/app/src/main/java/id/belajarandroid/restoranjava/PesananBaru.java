package id.belajarandroid.restoranjava;

import androidx.annotation.Keep;

import java.util.List;

/** Yang dikirim ke server. Harganya sengaja tidak ada, karena server yang menghitung. */
@Keep
public record PesananBaru(String idPermintaan, int meja, List<Item> item) {

    @Keep
    public record Item(int menuId, int jumlah, String catatan) {
    }
}
