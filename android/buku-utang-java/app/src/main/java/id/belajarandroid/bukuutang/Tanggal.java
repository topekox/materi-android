package id.belajarandroid.bukuutang;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

/**
 * Tanggal tanpa jam, disimpan sebagai nomor hari sejak 1 Januari 1970. Nomornya tidak bergantung
 * pada zona waktu, jadi tanggalnya tidak bergeser saat pengguna bepergian.
 */
final class Tanggal {

    static final long MILIDETIK_SEHARI = 24 * 60 * 60 * 1000L;

    private static final Locale INDONESIA = Locale.forLanguageTag("id-ID");

    private Tanggal() {
    }

    /** Nomor hari di zona waktu tertentu pada saat {@code waktu}. */
    static long hari(long waktu, TimeZone zona) {
        return Math.floorDiv(waktu + zona.getOffset(waktu), MILIDETIK_SEHARI);
    }

    static long hariIni() {
        return hari(System.currentTimeMillis(), TimeZone.getDefault());
    }

    /** Pemilih tanggal Material memakai tengah malam UTC. */
    static long dariPemilih(long tengahMalamUtc) {
        return Math.floorDiv(tengahMalamUtc, MILIDETIK_SEHARI);
    }

    static long untukPemilih(long hari) {
        return hari * MILIDETIK_SEHARI;
    }

    static String tulis(long hari) {
        SimpleDateFormat format = new SimpleDateFormat("d MMM yyyy", INDONESIA);
        format.setTimeZone(TimeZone.getTimeZone("UTC"));
        return format.format(new Date(untukPemilih(hari)));
    }

    static String tulisWaktu(long waktu) {
        return new SimpleDateFormat("d MMM yyyy, HH.mm", INDONESIA).format(new Date(waktu));
    }
}
