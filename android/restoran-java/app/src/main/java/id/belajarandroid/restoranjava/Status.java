package id.belajarandroid.restoranjava;

import androidx.annotation.Keep;
import androidx.annotation.StringRes;

/** Namanya harus sama dengan yang dikirim server. */
@Keep
public enum Status {
    BARU(R.string.status_baru),
    DIMASAK(R.string.status_dimasak),
    SIAP(R.string.status_siap),
    DIHIDANGKAN(R.string.status_dihidangkan),
    LUNAS(R.string.status_lunas),
    DIBATALKAN(R.string.status_dibatalkan);

    @StringRes
    final int teks;

    Status(@StringRes int teks) {
        this.teks = teks;
    }

    boolean selesai() {
        return this == LUNAS || this == DIBATALKAN;
    }
}
