package id.belajarandroid.kabarrt;

import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

import java.util.regex.Pattern;

/** Pesan untuk setiap kolom, atau null kalau isinya sudah benar. */
public record KesalahanIsian(
        @Nullable @StringRes Integer nama,
        @Nullable @StringRes Integer email,
        @Nullable @StringRes Integer sandi) {

    private static final int PANJANG_SANDI = 8;
    private static final Pattern POLA_EMAIL = Pattern.compile("\\S+@\\S+\\.\\S+");

    static KesalahanIsian periksa(boolean mendaftar, String nama, String email, String sandi) {
        Integer salahSandi = null;
        if (sandi.isEmpty()) {
            salahSandi = R.string.isi_sandi;
        } else if (mendaftar && sandi.length() < PANJANG_SANDI) {
            salahSandi = R.string.sandi_pendek;
        }
        return new KesalahanIsian(
                mendaftar && nama.isEmpty() ? R.string.isi_nama : null,
                POLA_EMAIL.matcher(email).matches() ? null : R.string.isi_email,
                salahSandi);
    }

    boolean kosong() {
        return nama == null && email == null && sandi == null;
    }
}
