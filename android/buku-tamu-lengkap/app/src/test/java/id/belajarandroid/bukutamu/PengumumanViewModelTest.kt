package id.belajarandroid.bukutamu

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

private class PengumumanPalsu : PengumumanRepository {
    override val aktif = MutableStateFlow(false)
    override suspend fun ubah(aktif: Boolean) {
        this.aktif.value = aktif
    }
    override suspend fun sinkronkan() = Unit
}

@OptIn(ExperimentalCoroutinesApi::class)
class PengumumanViewModelTest {
    @get:Rule
    val aturan = AturanMain()

    private val repository = PengumumanPalsu()
    private val viewModel by lazy { PengumumanViewModel(repository) }

    private fun uji(isi: TestScope.() -> Unit) = runTest(aturan.dispatcher) {
        backgroundScope.launch { viewModel.aktif.collect {} }
        isi()
    }

    @Test
    fun menyalakanLaluMematikan() = uji {
        viewModel.nyalakan(boleh = true)
        assertTrue(viewModel.aktif.value)
        assertEquals("Pengumuman dinyalakan.", viewModel.info)

        viewModel.matikan()
        assertFalse(viewModel.aktif.value)
        assertFalse(repository.aktif.value)
    }

    @Test
    fun izinDitolakTidakBerlangganan() = uji {
        viewModel.nyalakan(boleh = false)
        assertFalse(repository.aktif.value)
        assertEquals("Izinkan notifikasi Buku Tamu di Pengaturan HP.", viewModel.info)
    }

    @Test
    fun loncengMatiSaatDiblokirDariPengaturan() = uji {
        viewModel.nyalakan(boleh = true)
        viewModel.perbaruiIzin(boleh = false)
        assertFalse(viewModel.aktif.value)

        viewModel.perbaruiIzin(boleh = true)
        assertTrue(viewModel.aktif.value)
    }
}
