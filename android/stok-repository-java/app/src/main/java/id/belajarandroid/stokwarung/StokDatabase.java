package id.belajarandroid.stokwarung;

import androidx.room.Database;
import androidx.room.RoomDatabase;

@Database(entities = {Barang.class, Kategori.class}, version = 2)
public abstract class StokDatabase extends RoomDatabase {

    public abstract BarangDao barangDao();
}
