package id.belajarandroid.patungan;

import java.util.Locale;
import java.util.regex.Pattern;

/** Mengubah teks menjadi rupiah, dan sebaliknya. */
public final class Nominal {

    public static final long MAKSIMAL = 1_000_000_000L;

    /** Tanpa titik (25000), atau dengan titik tepat setiap tiga angka (25.000). */
    private static final Pattern POLA = Pattern.compile("\\d{1,3}(\\.\\d{3})+|\\d+");

    private Nominal() {
    }

    public static long baca(String teks) throws IsianSalahException {
        String rapi = teks.trim();
        if (!POLA.matcher(rapi).matches()) {
            throw new IsianSalahException(KesalahanIsian.BUKAN_ANGKA);
        }
        String angka = rapi.replace(".", "").replaceFirst("^0+", "");
        if (angka.isEmpty()) {
            throw new IsianSalahException(KesalahanIsian.NOL);
        }
        // Panjangnya diperiksa dulu, karena long tidak muat menampung angka yang sangat panjang.
        if (angka.length() > 10 || Long.parseLong(angka) > MAKSIMAL) {
            throw new IsianSalahException(KesalahanIsian.TERLALU_BESAR);
        }
        return Long.parseLong(angka);
    }

    public static String tulis(long rupiah) {
        return String.format(Locale.forLanguageTag("id-ID"), "Rp %,d", rupiah);
    }
}
