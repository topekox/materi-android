package id.belajarandroid.dompet

import androidx.room3.testing.MigrationTestHelper
import androidx.sqlite.driver.AndroidSQLiteDriver
import androidx.sqlite.execSQL
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MigrasiTest {
    private val instrumentasi = InstrumentationRegistry.getInstrumentation()

    @get:Rule
    val alat = MigrationTestHelper(
        instrumentation = instrumentasi,
        file = instrumentasi.targetContext.getDatabasePath(NAMA),
        driver = AndroidSQLiteDriver(),
        databaseClass = DompetDatabase::class
    )

    // Sisa test sebelumnya membuat createDatabase gagal.
    @Before
    fun hapusSisa() {
        instrumentasi.targetContext.deleteDatabase(NAMA)
    }

    @Test
    fun dataVersi1SampaiKeVersi3() = runBlocking {
        alat.createDatabase(1).apply {
            execSQL("INSERT INTO pengeluaran VALUES (4, 'Kopi susu', 15000, 'Makanan', 100)")
            execSQL("INSERT INTO pengeluaran VALUES (7, 'Kado', 50000, 'Hadiah', 200)")
            close()
        }

        val baru = alat.runMigrationsAndValidate(3, listOf(Migrasi2Ke3))

        val hasil = baru.prepare(
            """
            SELECT p.id, p.nama, p.jumlah, p.catatan, k.nama
            FROM pengeluaran AS p JOIN kategori AS k ON k.id = p.kategoriId
            ORDER BY p.id
            """
        )
        assertTrue(hasil.step())
        assertEquals(4L, hasil.getLong(0))
        assertEquals("Kopi susu", hasil.getText(1))
        assertEquals(15_000L, hasil.getLong(2))
        assertEquals("", hasil.getText(3))
        assertEquals("Makanan", hasil.getText(4))
        assertTrue(hasil.step())
        assertEquals("Hadiah", hasil.getText(4))
        assertFalse(hasil.step())
        hasil.close()
        baru.close()
    }

    private companion object {
        const val NAMA = "uji-migrasi.db"
    }
}
