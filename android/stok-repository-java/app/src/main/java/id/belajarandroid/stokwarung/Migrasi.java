package id.belajarandroid.stokwarung;

import androidx.annotation.NonNull;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

final class Migrasi {

    /** Menambah tabel kategori, lalu kolom kategoriId di tabel barang. */
    static final Migration SATU_KE_DUA = new Migration(1, 2) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase db) {
            db.execSQL("CREATE TABLE IF NOT EXISTS `kategori` ("
                    + "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, "
                    + "`nama` TEXT NOT NULL COLLATE NOCASE)");
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_kategori_nama` "
                    + "ON `kategori` (`nama`)");
            db.execSQL("ALTER TABLE `barang` ADD COLUMN `kategoriId` INTEGER "
                    + "REFERENCES `kategori`(`id`) ON UPDATE NO ACTION ON DELETE SET NULL");
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_barang_kategoriId` "
                    + "ON `barang` (`kategoriId`)");
        }
    };

    private Migrasi() {
    }
}
