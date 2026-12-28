package id.belajarandroid.minumair;

import android.content.Context;
import android.content.SharedPreferences;

/** Satu-satunya class yang tahu nama file dan nama kuncinya. */
public class CatatanMinum {

    public static final int TARGET_AWAL = 8;

    private static final String KUNCI_NAMA = "nama";
    private static final String KUNCI_TARGET = "target";
    private static final String KUNCI_TANGGAL = "tanggal";
    private static final String KUNCI_GELAS = "gelas";

    private final SharedPreferences simpanan;

    public CatatanMinum(Context context) {
        simpanan = context.getSharedPreferences("minum", Context.MODE_PRIVATE);
    }

    public String nama() {
        return simpanan.getString(KUNCI_NAMA, "");
    }

    public void simpanNama(String nama) {
        simpanan.edit().putString(KUNCI_NAMA, nama).apply();
    }

    public int target() {
        return simpanan.getInt(KUNCI_TARGET, TARGET_AWAL);
    }

    public void simpanTarget(int target) {
        simpanan.edit().putInt(KUNCI_TARGET, target).apply();
    }

    public int gelas(String hariIni) {
        return gelasUntuk(hariIni, simpanan.getString(KUNCI_TANGGAL, ""),
                simpanan.getInt(KUNCI_GELAS, 0));
    }

    /** Tanggal dan jumlahnya ditulis dalam satu edit, jadi tidak mungkin hanya salah satu. */
    public void simpanGelas(String hariIni, int gelas) {
        simpanan.edit()
                .putString(KUNCI_TANGGAL, hariIni)
                .putInt(KUNCI_GELAS, Math.max(0, gelas))
                .apply();
    }

    public void hapusSemua() {
        simpanan.edit().clear().apply();
    }

    /** Hitungan kemarin tidak dipakai lagi. */
    static int gelasUntuk(String hariIni, String tanggalTersimpan, int gelasTersimpan) {
        return hariIni.equals(tanggalTersimpan) ? gelasTersimpan : 0;
    }
}
