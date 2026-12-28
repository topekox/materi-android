package id.belajarandroid.stokwarung;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.database.Cursor;

import androidx.room.testing.MigrationTestHelper;
import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.IOException;

@RunWith(AndroidJUnit4.class)
public class MigrasiTest {

    private static final String NAMA = "uji-migrasi.db";

    @Rule
    public final MigrationTestHelper pembantu = new MigrationTestHelper(
            InstrumentationRegistry.getInstrumentation(), StokDatabase.class);

    @Test
    public void barangLamaTetapAda() throws IOException {
        try (SupportSQLiteDatabase lama = pembantu.createDatabase(NAMA, 1)) {
            lama.execSQL("INSERT INTO barang (nama, harga, stok) VALUES ('Kopi', 12000, 2)");
        }

        SupportSQLiteDatabase baru = pembantu.runMigrationsAndValidate(
                NAMA, 2, true, Migrasi.SATU_KE_DUA);

        try (Cursor cursor = baru.query("SELECT nama, stok, kategoriId FROM barang")) {
            assertTrue(cursor.moveToFirst());
            assertEquals("Kopi", cursor.getString(0));
            assertEquals(2, cursor.getInt(1));
            assertTrue(cursor.isNull(2));
        }
    }
}
