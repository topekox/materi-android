package id.belajarandroid.dompet

import androidx.compose.runtime.snapshots.Snapshot
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DompetViewModelTest {
    @get:Rule
    val aturanMain = AturanMain()

    private val repository = DompetRepositoryPalsu()

    // lazy: ViewModel baru dibuat setelah aturanMain berjalan.
    private val viewModel by lazy { DompetViewModel(repository) }

    private val nama get() = viewModel.keadaan.value.daftar?.map { it.pengeluaran.nama }

    /** Berperan sebagai layar: tanpa pembaca, WhileSubscribed tidak mengambil data. */
    private suspend fun TestScope.bukaLayar() {
        repository.simpan(Pengeluaran(0, "Kopi susu", 15_000, waktu = 1, kategoriId = 1))
        repository.simpan(Pengeluaran(0, "Nasi goreng", 18_000, waktu = 2, kategoriId = 1))
        repository.simpan(Pengeluaran(0, "Bensin", 30_000, waktu = 3, kategoriId = 2))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.keadaan.collect {}
        }
    }

    @Test
    fun sebelumDibacaDaftarnyaNull() {
        assertNull(viewModel.keadaan.value.daftar)
    }

    @Test
    fun mencariDanMemilihKategori() = runTest {
        bukaLayar()
        assertEquals(listOf("Bensin", "Nasi goreng", "Kopi susu"), nama)

        viewModel.pilihKategori(1)
        assertEquals(listOf("Nasi goreng", "Kopi susu"), nama)

        viewModel.ubahKata("kopi")
        Snapshot.sendApplyNotifications() // di aplikasi, ini dilakukan oleh Compose
        assertEquals(listOf("Kopi susu"), nama)
    }

    @Test
    fun hapusLaluUrungkan() = runTest {
        bukaLayar()
        val bensin = viewModel.keadaan.value.daftar!!.first().pengeluaran

        viewModel.hapus(bensin)
        assertEquals(listOf("Nasi goreng", "Kopi susu"), nama)
        assertEquals(bensin, viewModel.keadaan.value.terhapus)

        viewModel.urungkanHapus()
        assertEquals(listOf("Bensin", "Nasi goreng", "Kopi susu"), nama)
        assertNull(viewModel.keadaan.value.terhapus)
    }

    @Test
    fun sisaAnggaranIkutBerubah() = runTest {
        bukaLayar()
        viewModel.ubahAnggaran(50_000)
        assertEquals(-13_000L, viewModel.keadaan.value.ringkasan.sisa)
    }
}
