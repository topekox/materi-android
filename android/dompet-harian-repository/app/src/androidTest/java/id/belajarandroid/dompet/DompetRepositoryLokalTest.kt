package id.belajarandroid.dompet

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.util.Calendar
import java.util.GregorianCalendar
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DompetRepositoryLokalTest {
    @get:Rule
    val folder = TemporaryFolder()

    private fun waktu(bulan: Int, hari: Int) = GregorianCalendar(2026, bulan, hari).timeInMillis

    @Test
    fun ringkasanHanyaMenghitungBulanIni() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val database = Room.inMemoryDatabaseBuilder<DompetDatabase>(context)
            .setDriver(AndroidSQLiteDriver())
            .addCallback(IsiKategoriAwal)
            .build()
        val repository = DompetRepositoryLokal(
            pengeluaranDao = database.pengeluaranDao(),
            kategoriDao = database.kategoriDao(),
            dataStore = PreferenceDataStoreFactory.create {
                folder.root.resolve("uji.preferences_pb")
            },
            sekarang = { waktu(Calendar.DECEMBER, 27) }
        )

        repository.simpan(
            Pengeluaran(0, "Bulan lalu", 90_000, waktu(Calendar.NOVEMBER, 30), kategoriId = 1)
        )
        repository.simpan(
            Pengeluaran(0, "Tanggal satu", 10_000, waktu(Calendar.DECEMBER, 1), kategoriId = 1)
        )
        assertEquals(Ringkasan(terpakai = 10_000, anggaran = 0), repository.ringkasan.first())

        repository.ubahAnggaran(50_000)
        assertEquals(40_000L, repository.ringkasan.first().sisa)
        database.close()
    }
}
