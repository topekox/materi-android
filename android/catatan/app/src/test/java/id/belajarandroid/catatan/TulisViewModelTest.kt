package id.belajarandroid.catatan

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TulisViewModelTest {
    @get:Rule
    val aturanMain = AturanMain()

    private val repository = CatatanRepositoryPalsu()

    private fun TestScope.buka(id: String) = TulisViewModel(
        savedStateHandle = SavedStateHandle(mapOf("id" to id)),
        repository = repository,
        jam = { 500 },
        lingkupAplikasi = this
    )

    @Test
    fun tersimpanWalauLayarSudahDitutup() = runTest {
        val viewModel = buka("a")
        viewModel.ubahJudul("Belanja")

        viewModel.simpan()
        viewModel.viewModelScope.cancel() // yang terjadi saat layar ditutup
        advanceUntilIdle()

        assertEquals(Catatan("a", "Belanja", "", diubah = 500), repository.isi.value["a"])
    }

    @Test
    fun disimpanBerkaliKaliTetapSatuCatatan() = runTest {
        val viewModel = buka("a")
        viewModel.ubahIsi("satu")
        viewModel.simpan()
        viewModel.ubahIsi("satu dua")
        viewModel.simpan()
        advanceUntilIdle()

        assertEquals(listOf("satu dua"), repository.isi.value.values.map { it.isi })
    }

    @Test
    fun hanyaMelihatTidakMengubahTanggal() = runTest {
        repository.simpan(Catatan("a", "Lama", "", diubah = 1))

        buka("a").simpan()
        advanceUntilIdle()

        assertEquals(1, repository.banyakSimpan)
        assertEquals(1L, repository.isi.value.getValue("a").diubah)
    }

    @Test
    fun catatanBaruYangKosongTidakDisimpan() = runTest {
        buka("a").simpan()
        advanceUntilIdle()
        assertTrue(repository.isi.value.isEmpty())
    }

    @Test
    fun setelahDihapusTidakDisimpanLagi() = runTest {
        val viewModel = buka("a")
        viewModel.ubahJudul("Batal")

        assertEquals("Batal", viewModel.lepaskan().judul)
        viewModel.simpan()
        advanceUntilIdle()

        assertTrue(repository.isi.value.isEmpty())
    }
}
