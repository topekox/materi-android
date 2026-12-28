package id.belajarandroid.stokwarung;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.DatabaseUtils;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;

/** Semua SQL untuk tabel barang. Panggil dari thread latar belakang. */
public class TabelBarang {

    private final StokHelper helper;

    public TabelBarang(StokHelper helper) {
        this.helper = helper;
    }

    public List<Barang> cari(String kata) {
        List<Barang> hasil = new ArrayList<>();
        String sql = """
                SELECT id, nama, harga, stok FROM barang
                WHERE instr(lower(nama), lower(?)) > 0
                ORDER BY nama COLLATE NOCASE""";
        try (Cursor cursor = helper.getReadableDatabase().rawQuery(sql, new String[]{kata})) {
            while (cursor.moveToNext()) {
                hasil.add(new Barang(
                        cursor.getLong(0),
                        cursor.getString(1),
                        cursor.getInt(2),
                        cursor.getInt(3)));
            }
        }
        return hasil;
    }

    public long nilaiStok() {
        return DatabaseUtils.longForQuery(helper.getReadableDatabase(),
                "SELECT COALESCE(SUM(harga * stok), 0) FROM barang", null);
    }

    public long tambah(Barang barang) {
        return helper.getWritableDatabase().insertOrThrow("barang", null, nilai(barang));
    }

    public void ubah(Barang barang) {
        helper.getWritableDatabase().update("barang", nilai(barang), "id = ?", id(barang));
    }

    public void hapus(Barang barang) {
        helper.getWritableDatabase().delete("barang", "id = ?", id(barang));
    }

    /** Dihitung oleh SQLite dari nilai terbaru, dan tidak pernah di bawah nol. */
    public void ubahStok(Barang barang, int selisih) {
        helper.getWritableDatabase().execSQL(
                "UPDATE barang SET stok = MAX(0, stok + ?) WHERE id = ?",
                new Object[]{selisih, barang.id()});
    }

    /** Semua tersimpan, atau tidak sama sekali. */
    public void tambahSemua(List<Barang> daftar) {
        SQLiteDatabase db = helper.getWritableDatabase();
        db.beginTransaction();
        try {
            for (Barang barang : daftar) {
                db.insertOrThrow("barang", null, nilai(barang));
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    private static ContentValues nilai(Barang barang) {
        ContentValues nilai = new ContentValues();
        if (barang.id() != 0) {
            nilai.put("id", barang.id());
        }
        nilai.put("nama", barang.nama());
        nilai.put("harga", barang.harga());
        nilai.put("stok", barang.stok());
        return nilai;
    }

    private static String[] id(Barang barang) {
        return new String[]{String.valueOf(barang.id())};
    }
}
