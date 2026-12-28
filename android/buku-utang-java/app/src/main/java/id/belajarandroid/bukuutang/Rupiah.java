package id.belajarandroid.bukuutang;

import java.util.Locale;
import java.util.regex.Pattern;

final class Rupiah {

    static final long MAKSIMAL = 1_000_000_000L;

    /** Tanpa titik (25000), atau dengan titik tepat setiap tiga angka (25.000). */
    private static final Pattern POLA = Pattern.compile("\\d{1,3}(\\.\\d{3})+|\\d{1,10}");

    private Rupiah() {
    }

    static String tulis(long nilai) {
        return String.format(Locale.forLanguageTag("id-ID"), "Rp %,d", nilai);
    }

    /** Mengembalikan 0 kalau teksnya bukan jumlah uang yang bisa dicatat. */
    static long baca(String teks) {
        String rapi = teks.trim();
        if (rapi.length() > 13 || !POLA.matcher(rapi).matches()) {
            return 0;
        }
        long nilai = Long.parseLong(rapi.replace(".", ""));
        return nilai > MAKSIMAL ? 0 : nilai;
    }
}
