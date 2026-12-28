package id.belajarandroid.restoranjava;

import android.content.Context;

import androidx.annotation.StringRes;

/** Pesan untuk pengguna: dari server, atau dari strings.xml kalau server tidak memberikannya. */
public record Pesan(String dariServer, @StringRes int sumber, int kode) {

    static Pesan server(String teks) {
        return new Pesan(teks, 0, 0);
    }

    static Pesan sumber(@StringRes int sumber) {
        return new Pesan(null, sumber, 0);
    }

    static Pesan kode(int kode) {
        return new Pesan(null, R.string.server_bermasalah, kode);
    }

    public String tulis(Context context) {
        return dariServer != null ? dariServer : context.getString(sumber, kode);
    }
}
