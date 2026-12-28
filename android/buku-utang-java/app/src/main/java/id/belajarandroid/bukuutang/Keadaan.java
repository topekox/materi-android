package id.belajarandroid.bukuutang;

import android.content.Context;

import androidx.annotation.AttrRes;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

/** Keterangan di bawah nama: lunas, tanpa tanggal, belum, hari ini, atau terlambat. */
enum Keadaan {
    LUNAS(R.string.lunas, false),
    TANPA_TANGGAL(R.string.tanpa_tanggal, false),
    BELUM(R.string.jatuh_tempo, false),
    HARI_INI(R.string.jatuh_tempo_hari_ini, true),
    TERLAMBAT(R.string.terlambat, true);

    @StringRes
    private final int teks;
    private final boolean penting;

    Keadaan(@StringRes int teks, boolean penting) {
        this.teks = teks;
        this.penting = penting;
    }

    static Keadaan dari(OrangSisa baris, long hariIni) {
        Long tempo = baris.orang().jatuhTempo();
        if (baris.sisa() == 0) {
            return LUNAS;
        }
        if (tempo == null) {
            return TANPA_TANGGAL;
        }
        if (tempo == hariIni) {
            return HARI_INI;
        }
        return tempo < hariIni ? TERLAMBAT : BELUM;
    }

    String tulis(Context context, @Nullable Long tempo) {
        return context.getString(teks, tempo == null ? "" : Tanggal.tulis(tempo));
    }

    @AttrRes
    int warna() {
        return penting ? androidx.appcompat.R.attr.colorError
                : com.google.android.material.R.attr.colorOnSurfaceVariant;
    }
}
