package id.belajarandroid.dompet

import androidx.room3.AutoMigration
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

@Database(
    entities = [Pengeluaran::class, Kategori::class],
    version = 3,
    autoMigrations = [AutoMigration(from = 1, to = 2)]
)
abstract class DompetDatabase : RoomDatabase() {
    abstract fun pengeluaranDao(): PengeluaranDao
    abstract fun kategoriDao(): KategoriDao
}

/** Mengisi kategori awal saat database baru dibuat. */
object IsiKategoriAwal : RoomDatabase.Callback() {
    override suspend fun onCreate(connection: SQLiteConnection) {
        tambahKategoriAwal(connection)
    }
}

/** Versi 3: nama kategori pindah dari teks ke tabel sendiri. */
object Migrasi2Ke3 : Migration(2, 3) {
    override suspend fun migrate(connection: SQLiteConnection) {
        // 1. Buat tabel kategori, lalu isi dari kategori awal dan data lama.
        connection.execSQL(
            """
            CREATE TABLE kategori (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                nama TEXT NOT NULL
            )
            """
        )
        connection.execSQL("CREATE UNIQUE INDEX index_kategori_nama ON kategori (nama)")
        tambahKategoriAwal(connection)
        connection.execSQL(
            "INSERT OR IGNORE INTO kategori (nama) SELECT DISTINCT kategori FROM pengeluaran"
        )

        // 2. Buat tabel pengeluaran dengan bentuk baru.
        connection.execSQL(
            """
            CREATE TABLE pengeluaran_baru (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                nama TEXT NOT NULL,
                jumlah INTEGER NOT NULL,
                waktu INTEGER NOT NULL,
                catatan TEXT NOT NULL DEFAULT '',
                kategoriId INTEGER NOT NULL,
                FOREIGN KEY (kategoriId) REFERENCES kategori (id) ON DELETE RESTRICT
            )
            """
        )

        // 3. Salin data lama. Nama kategori ditukar dengan id-nya.
        connection.execSQL(
            """
            INSERT INTO pengeluaran_baru (id, nama, jumlah, waktu, catatan, kategoriId)
            SELECT p.id, p.nama, p.jumlah, p.waktu, p.catatan, k.id
            FROM pengeluaran AS p
            JOIN kategori AS k ON k.nama = p.kategori
            """
        )

        // 4. Ganti tabel lama dengan yang baru.
        connection.execSQL("DROP TABLE pengeluaran")
        connection.execSQL("ALTER TABLE pengeluaran_baru RENAME TO pengeluaran")
        connection.execSQL("CREATE INDEX index_pengeluaran_kategoriId ON pengeluaran (kategoriId)")
    }
}

private fun tambahKategoriAwal(connection: SQLiteConnection) {
    for (nama in kategoriAwal) {
        connection.execSQL("INSERT INTO kategori (nama) VALUES ('$nama')")
    }
}
