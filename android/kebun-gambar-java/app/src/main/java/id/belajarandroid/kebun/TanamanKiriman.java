package id.belajarandroid.kebun;

import androidx.annotation.Keep;

/** Yang dikirim ke server. Id tidak ikut, karena server yang menentukannya. */
@Keep
public record TanamanKiriman(String nama, int jarakSiram, String catatan) {
}
