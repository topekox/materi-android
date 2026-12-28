package id.belajarandroid.stokwarung;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {Barang.class, Kategori.class}, version = 2)
public abstract class StokDatabase extends RoomDatabase {

    private static StokDatabase satuSatunya;

    public abstract BarangDao barangDao();

    /** Seluruh aplikasi memakai objek yang sama. */
    public static synchronized StokDatabase ambil(Context context) {
        if (satuSatunya == null) {
            satuSatunya = Room.databaseBuilder(
                            context.getApplicationContext(), StokDatabase.class, "stok-room.db")
                    .addMigrations(Migrasi.SATU_KE_DUA)
                    .build();
        }
        return satuSatunya;
    }
}
