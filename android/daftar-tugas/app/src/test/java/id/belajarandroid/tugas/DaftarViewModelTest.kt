package id.belajarandroid.tugas

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

private const val MENIT = 60_000L

@OptIn(ExperimentalCoroutinesApi::class)
class DaftarViewModelTest {
    @get:Rule
    val aturan = AturanMain()

    private var sekarang = 100 * MENIT
    private val dao = TugasDaoPalsu()
    private val pengingat = PengingatPalsu()
    private val jam = Jam { sekarang }
    private val viewModel by lazy {
        DaftarViewModel(TugasRepositoryLokal(dao, pengingat, jam), jam)
    }

    private fun TestScope.amati() {
        backgroundScope.launch { viewModel.keadaan.collect {} }
        testScheduler.runCurrent()
    }

    @Test
    fun tugasPindahKeTerlambatDenganSendirinya() = runTest {
        dao.simpan(Tugas(judul = "Bayar listrik", tenggat = 101 * MENIT))
        amati()
        assertEquals(setOf(Kelompok.HARI_INI), viewModel.keadaan.value.kelompok?.keys)

        sekarang += MENIT
        advanceTimeBy(MENIT + 1)
        assertEquals(setOf(Kelompok.TERLAMBAT), viewModel.keadaan.value.kelompok?.keys)
    }

    @Test
    fun urungkanMengembalikanTugasDanAlarmnya() = runTest {
        dao.simpan(Tugas(judul = "Bayar listrik", tenggat = 200 * MENIT))
        amati()
        val tugas = dao.ambil(1)!!

        viewModel.hapus(tugas)
        testScheduler.runCurrent()
        assertEquals(tugas, viewModel.keadaan.value.terhapus)
        assertNull(dao.ambil(1))

        viewModel.urungkanHapus()
        testScheduler.runCurrent()
        assertEquals(tugas, dao.ambil(1))
        assertEquals(mapOf(1L to 200 * MENIT), pengingat.terpasang)
    }
}
