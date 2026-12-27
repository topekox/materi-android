package id.belajarandroid.catatan

import androidx.compose.runtime.snapshots.Snapshot
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DaftarViewModelTest {
    @get:Rule
    val aturanMain = AturanMain()

    private val repository = CatatanRepositoryPalsu()
    private val viewModel by lazy { DaftarViewModel(repository) }

    private val judul get() = viewModel.keadaan.value.daftar?.map { it.judul }

    private suspend fun TestScope.bukaLayar() {
        repository.simpan(Catatan("1", "Resep", "santan", diubah = 1))
        repository.simpan(Catatan("2", "belanja", "telur", diubah = 2))
        repository.simpan(Catatan("3", "Tugas", "santai dulu", diubah = 3))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.keadaan.collect {}
        }
    }

    @Test
    fun mengurutkanDanMenyematkan() = runTest {
        bukaLayar()
        assertEquals(listOf("Tugas", "belanja", "Resep"), judul)

        viewModel.ubahUrutan(Urutan.JUDUL)
        assertEquals(listOf("belanja", "Resep", "Tugas"), judul)

        viewModel.ubahSematan(repository.isi.value.getValue("3"))
        assertEquals(listOf("Tugas", "belanja", "Resep"), judul)
    }

    @Test
    fun mencariDiJudulDanIsi() = runTest {
        bukaLayar()
        viewModel.ubahKata("SANTA")
        Snapshot.sendApplyNotifications()
        assertEquals(listOf("Tugas", "Resep"), judul)
    }

    @Test
    fun hapusLaluUrungkan() = runTest {
        bukaLayar()
        viewModel.hapus(repository.isi.value.getValue("2"))
        assertEquals(listOf("Tugas", "Resep"), judul)

        viewModel.urungkanHapus()
        advanceUntilIdle()
        assertEquals(listOf("Tugas", "belanja", "Resep"), judul)
        assertNull(viewModel.keadaan.value.terhapus)
    }
}
