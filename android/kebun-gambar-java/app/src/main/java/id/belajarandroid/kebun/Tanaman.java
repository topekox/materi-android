package id.belajarandroid.kebun;

import androidx.annotation.Keep;

/** Nama isinya harus sama dengan nama di JSON, jadi R8 tidak boleh menggantinya. */
@Keep
public record Tanaman(long id, String nama, int jarakSiram, String catatan, String gambar) {
}
