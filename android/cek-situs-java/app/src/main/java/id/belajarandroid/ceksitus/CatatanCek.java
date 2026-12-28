package id.belajarandroid.ceksitus;

import android.content.Context;
import android.content.SharedPreferences;

/** Menyimpan hasil pengecekan terakhir. SharedPreferences dibahas di 10.5. */
public class CatatanCek {

    public static final int BELUM_ADA = 0;
    public static final int TIDAK_TERHUBUNG = -1;

    private static final String KUNCI_KODE = "kode";
    private static final String KUNCI_WAKTU = "waktu";

    private final SharedPreferences simpanan;

    public CatatanCek(Context context) {
        simpanan = context.getSharedPreferences("catatan_cek", Context.MODE_PRIVATE);
    }

    public void simpan(int kode, long waktu) {
        simpanan.edit().putInt(KUNCI_KODE, kode).putLong(KUNCI_WAKTU, waktu).apply();
    }

    public int kode() {
        return simpanan.getInt(KUNCI_KODE, BELUM_ADA);
    }

    public long waktu() {
        return simpanan.getLong(KUNCI_WAKTU, 0);
    }
}
