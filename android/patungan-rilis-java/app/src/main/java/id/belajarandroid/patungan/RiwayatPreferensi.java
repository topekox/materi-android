package id.belajarandroid.patungan;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/** Riwayat disimpan sebagai satu teks JSON di SharedPreferences. */
public class RiwayatPreferensi implements RiwayatRepository {

    private static final String KUNCI = "daftar";

    private final SharedPreferences preferensi;

    public RiwayatPreferensi(Context context) {
        preferensi = context.getApplicationContext()
                .getSharedPreferences("riwayat", Context.MODE_PRIVATE);
    }

    @Override
    public List<Riwayat> semua() {
        List<Riwayat> daftar = new ArrayList<>();
        try {
            JSONArray isi = new JSONArray(preferensi.getString(KUNCI, "[]"));
            for (int i = 0; i < isi.length(); i++) {
                JSONObject objek = isi.getJSONObject(i);
                daftar.add(new Riwayat(objek.getString("acara"), objek.getInt("orang"),
                        objek.getLong("perOrang"), objek.getLong("waktu")));
            }
        } catch (JSONException e) {
            throw new IllegalStateException("Riwayat tidak bisa dibaca", e);
        }
        return daftar;
    }

    @Override
    public void simpan(Riwayat riwayat) {
        List<Riwayat> daftar = semua();
        daftar.add(0, riwayat);
        JSONArray isi = new JSONArray();
        try {
            for (Riwayat r : daftar) {
                isi.put(new JSONObject()
                        .put("acara", r.acara())
                        .put("orang", r.orang())
                        .put("perOrang", r.perOrang())
                        .put("waktu", r.waktu()));
            }
        } catch (JSONException e) {
            throw new IllegalStateException("Riwayat tidak bisa ditulis", e);
        }
        preferensi.edit().putString(KUNCI, isi.toString()).apply();
    }

    @Override
    public void hapusSemua() {
        preferensi.edit().remove(KUNCI).apply();
    }
}
