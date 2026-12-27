package id.belajarandroid.dompet

import android.content.Context
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PengeluaranDaoTest {
    private lateinit var database: DompetDatabase
    private lateinit var dao: PengeluaranDao

    @Before
    fun siapkan() {
        // Database di memori: selalu kosong di awal dan hilang setelah test.
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder<DompetDatabase>(context)
            .setDriver(AndroidSQLiteDriver())
            .build()
        dao = database.pengeluaranDao()
    }

    @After
    fun tutup() = database.close()

    private fun contoh(nama: String, jumlah: Long, waktu: Long) =
        Pengeluaran(nama = nama, jumlah = jumlah, kategori = "Makanan", waktu = waktu)

    @Test
    fun yangTerbaruTampilPertama() = runBlocking {
        dao.tambah(contoh("Kopi", 15_000, waktu = 1))
        dao.tambah(contoh("Nasi goreng", 18_000, waktu = 2))
        assertEquals(listOf("Nasi goreng", "Kopi"), dao.semua().first().map { it.nama })
    }

    @Test
    fun totalMengikutiIsiTabel() = runBlocking {
        assertEquals(0L, dao.total().first())
        dao.tambah(contoh("Kopi", 15_000, waktu = 1))
        dao.tambah(contoh("Nasi goreng", 18_000, waktu = 2))
        assertEquals(33_000L, dao.total().first())
        dao.hapus(dao.semua().first().first())
        assertEquals(15_000L, dao.total().first())
    }
}
