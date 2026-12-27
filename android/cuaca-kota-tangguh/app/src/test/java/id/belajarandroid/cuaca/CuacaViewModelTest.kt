package id.belajarandroid.cuaca

import java.io.IOException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

val contohCuaca = Cuaca(
    id = 1,
    kota = "Jakarta",
    suhu = 30,
    keadaan = "Gerimis",
    kelembapan = 75,
    angin = 11,
    perkiraan = listOf(Perkiraan("Minggu", 30)),
    diambil = 0
)

private class RepositoryPalsu : CuacaRepository {
    override val cuaca = MutableStateFlow(emptyList<Cuaca>())
    var kesalahan: Exception? = null
    var dipanggil = 0

    override suspend fun segarkan(paksa: Boolean) {
        dipanggil++
        delay(100)
        kesalahan?.let { throw it }
        cuaca.value = listOf(contohCuaca)
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class CuacaViewModelTest {
    @get:Rule
    val aturan = AturanMain()

    private val repository = RepositoryPalsu()
    private val viewModel by lazy { CuacaViewModel(repository) }

    /** Meniru layar yang sedang tampil, karena WhileSubscribed menunggu pembaca. */
    private fun TestScope.tampilkan() {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.keadaan.collect {}
        }
    }

    @Test
    fun memuatLaluBerhasil() = runTest {
        tampilkan()
        viewModel.segarkan(paksa = false)
        assertEquals(KeadaanCuaca.Memuat, viewModel.keadaan.value)

        advanceUntilIdle()
        assertEquals(KeadaanCuaca.Berhasil(listOf(contohCuaca)), viewModel.keadaan.value)
    }

    @Test
    fun gagalTanpaDataMenampilkanLayarGagal() = runTest {
        repository.kesalahan = IOException()
        tampilkan()
        viewModel.segarkan(paksa = false)
        advanceUntilIdle()
        assertEquals(KeadaanCuaca.Gagal(Masalah.INTERNET), viewModel.keadaan.value)
    }

    @Test
    fun gagalSaatMenyegarkanTetapMenampilkanDataLama() = runTest {
        repository.cuaca.value = listOf(contohCuaca)
        repository.kesalahan = IOException()
        tampilkan()

        viewModel.segarkan(paksa = true)
        assertEquals(
            KeadaanCuaca.Berhasil(listOf(contohCuaca), menyegarkan = true),
            viewModel.keadaan.value
        )

        advanceUntilIdle()
        assertEquals(
            KeadaanCuaca.Berhasil(listOf(contohCuaca), pesan = Masalah.INTERNET.pesan),
            viewModel.keadaan.value
        )

        viewModel.pesanSelesai()
        assertEquals(KeadaanCuaca.Berhasil(listOf(contohCuaca)), viewModel.keadaan.value)
    }

    @Test
    fun ketukanBerulangHanyaSatuPermintaan() = runTest {
        tampilkan()
        repeat(5) { viewModel.segarkan(paksa = true) }
        advanceUntilIdle()
        assertEquals(1, repository.dipanggil)
    }
}
