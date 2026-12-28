package id.belajarandroid.bukuutang;

import androidx.room.Database;
import androidx.room.RoomDatabase;

@Database(entities = {Orang.class, Transaksi.class}, version = 1)
public abstract class UtangDatabase extends RoomDatabase {

    public abstract UtangDao dao();
}
