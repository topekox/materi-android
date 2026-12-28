package id.belajarandroid.restoranjava;

import androidx.room.Database;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

@Database(
        entities = {Hidangan.class, ItemKeranjang.class, Pengiriman.class, Pesanan.class},
        version = 1)
@TypeConverters(Konverter.class)
public abstract class RestoranDatabase extends RoomDatabase {

    public abstract RestoranDao dao();
}
