package id.belajarandroid.kebun;

import androidx.room.Database;
import androidx.room.RoomDatabase;

@Database(entities = Tanaman.class, version = 1)
public abstract class KebunDatabase extends RoomDatabase {

    public abstract TanamanDao tanamanDao();
}
