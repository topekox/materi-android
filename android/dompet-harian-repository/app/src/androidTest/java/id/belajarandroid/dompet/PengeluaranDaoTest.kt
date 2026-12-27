package id.belajarandroid.dompet

import android.content.Context
import android.database.sqlite.SQLiteConstraintException
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PengeluaranDaoTest {
    private lateinit var database: DompetDatabase
    private lateinit var pengeluaranDao: PengeluaranDao
    private lateinit var kategoriDao: KategoriDao

    // Id kategori awal mengikuti urutannya: Makanan 1, Transportasi 2.
    private val kopi = Pengeluaran(1, "Kopi susu", 15_000, waktu = 1, kategoriId = 1)
    private val nasi = Pengeluaran(2, "Nasi goreng", 18_000, waktu = 2, kategoriId = 1)
    private val bensin = Pengeluaran(3, "Bensin", 30_000, waktu = 3, kategoriId = 2)

    @Before
    fun siapkan() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder<DompetDatabase>(context)
            .setDriver(AndroidSQLiteDriver())
            .addCallback(IsiKategoriAwal)
            .build()
        pengeluaranDao = database.pengeluaranDao()
        kategoriDao = database.kategoriDao()
        for (contoh in listOf(kopi, nasi, bensin)) pengeluaranDao.simpan(contoh)
    }

    @After
    fun tutup() = database.close()

    private suspend fun nama(kata: String = "", kategoriId: Int? = null) =
        pengeluaranDao.cari(kata, kategoriId).first().map { it.pengeluaran.nama }

    @Test
    fun mencariDanMenyaring() = runBlocking {
        assertEquals(listOf("Bensin", "Nasi goreng", "Kopi susu"), nama())
        assertEquals(listOf("Nasi goreng"), nama(kata = "GORENG"))
        assertEquals(listOf("Nasi goreng", "Kopi susu"), nama(kategoriId = 1))
        assertEquals(emptyList<String>(), nama(kata = "kopi", kategoriId = 2))
    }

    @Test
    fun kategoriIkutTerbaca() = runBlocking {
        val lengkap = pengeluaranDao.cari("Bensin", null).first().single()
        assertEquals("Transportasi", lengkap.kategori.nama)
    }

    @Test
    fun mengubahTidakMenambahBaris() = runBlocking {
        pengeluaranDao.simpan(kopi.copy(nama = "Teh", jumlah = 5_000))
        assertEquals(listOf("Bensin", "Nasi goreng", "Teh"), nama())
    }

    @Test
    fun kategoriKosongTotalnyaNol() = runBlocking {
        val total = kategoriDao.denganTotal().first().associate { it.nama to it.total }
        assertEquals(33_000L, total["Makanan"])
        assertEquals(30_000L, total["Transportasi"])
        assertEquals(0L, total["Belanja"])
    }

    @Test
    fun aturanTabelDijaga() = runBlocking {
        // Kategori 99 tidak ada.
        assertDitolak { pengeluaranDao.simpan(kopi.copy(id = 0, kategoriId = 99)) }
        // Makanan masih dipakai.
        assertDitolak { kategoriDao.hapus(Kategori(1, "Makanan")) }
        // Nama kategori harus unik.
        assertDitolak { kategoriDao.tambah(Kategori(nama = "Makanan")) }
        // Belanja belum dipakai, jadi boleh dihapus.
        kategoriDao.hapus(Kategori(3, "Belanja"))
        assertEquals(3, kategoriDao.denganTotal().first().size)
    }

    private suspend fun assertDitolak(isi: suspend () -> Unit) {
        val hasil = runCatching { isi() }
        assertTrue("$hasil", hasil.exceptionOrNull() is SQLiteConstraintException)
    }
}
