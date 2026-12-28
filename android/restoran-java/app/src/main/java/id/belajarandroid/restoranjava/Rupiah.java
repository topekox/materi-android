package id.belajarandroid.restoranjava;

import java.util.Locale;

final class Rupiah {

    private Rupiah() {
    }

    static String tulis(long nilai) {
        return String.format(Locale.forLanguageTag("id-ID"), "Rp %,d", nilai);
    }
}
