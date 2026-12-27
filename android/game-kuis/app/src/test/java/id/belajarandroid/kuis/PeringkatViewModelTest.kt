package id.belajarandroid.kuis

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class PeringkatViewModelTest {
    @get:Rule
    val aturan = AturanMain()

    private val repository = KuisRepositoryPalsu()
    private val viewModel by lazy { PeringkatViewModel(AkunRepositoryPalsu(), repository) }

    @Test
    fun gagalLaluCobaLagi() = runTest {
        repository.terputus = true
        val pendengar = launch(aturan.dispatcher) { viewModel.keadaan.collect {} }
        assertEquals(KeadaanPeringkat.Gagal, viewModel.keadaan.first())

        repository.terputus = false
        repository.daftarSkor.value = listOf(Skor("2", "Budi", 900, 1))
        viewModel.cobaLagi()
        assertEquals(KeadaanPeringkat.Ada(repository.daftarSkor.value), viewModel.keadaan.first())
        pendengar.cancel()
    }
}
