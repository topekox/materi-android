package id.belajarandroid.stokwarung;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/** Membuat file database dan tabelnya saat pertama kali dipakai. */
public class StokHelper extends SQLiteOpenHelper {

    private static final int VERSI = 1;

    /** Nama null membuat database di memori, dipakai oleh test. */
    public StokHelper(Context context, String nama) {
        super(context, nama, null, VERSI);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("""
                CREATE TABLE barang (
                    id INTEGER PRIMARY KEY,
                    nama TEXT NOT NULL,
                    harga INTEGER NOT NULL,
                    stok INTEGER NOT NULL
                )""");
    }

    /** Dijalankan kalau VERSI dinaikkan. Belum ada versi lama, jadi masih kosong. */
    @Override
    public void onUpgrade(SQLiteDatabase db, int versiLama, int versiBaru) {
    }
}
