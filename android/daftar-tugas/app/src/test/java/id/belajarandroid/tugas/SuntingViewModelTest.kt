package id.belajarandroid.tugas

import androidx.lifecycle.SavedStateHandle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class SuntingViewModelTest {
    @get:Rule
    val aturan = AturanMain()

    private val jam = Jam { 1_000 }
    private val dao = TugasDaoPalsu()
    private val repository = TugasRepositoryLokal(dao, PengingatPalsu(), jam)

    private fun buka(id: Long) =
        SuntingViewModel(SavedStateHandle(mapOf("id" to id)), repository, jam)

    @Test
    fun tugasBaruDisimpan() = runTest {
        val viewModel = buka(0)
        viewModel.ubahIsian(IsianTugas(judul = " Servis motor ", tenggat = 5_000))
        viewModel.simpan()

        assertTrue(viewModel.tutup)
        assertEquals(Tugas(1, "Servis motor", tenggat = 5_000), dao.ambil(1))
    }

    @Test
    fun judulKosongDanWaktuLewatDitolak() = runTest {
        val viewModel = buka(0)
        viewModel.simpan()
        assertEquals("Tulis judul tugasnya dulu.", viewModel.kesalahan)

        viewModel.ubahIsian(IsianTugas(judul = "Servis motor", tenggat = 1_000))
        viewModel.simpan()
        assertTrue(viewModel.kesalahan!!.startsWith("Waktunya sudah lewat."))
        assertFalse(viewModel.tutup)
        assertEquals(emptyMap<Long, Tugas>(), dao.isi.value)
    }

    @Test
    fun judulTugasTerlambatTetapBisaDiubah() = runTest {
        dao.simpan(Tugas(judul = "Bayar listrk", tenggat = 500, diingatkan = true))
        val viewModel = buka(1)
        viewModel.ubahIsian(viewModel.isian.copy(judul = "Bayar listrik"))
        viewModel.simpan()

        assertEquals("Bayar listrik", dao.ambil(1)?.judul)
        assertTrue("jangan diingatkan dua kali", dao.ambil(1)!!.diingatkan)
    }

    @Test
    fun tenggatBaruAkanDiingatkanLagi() = runTest {
        dao.simpan(Tugas(judul = "Bayar listrik", tenggat = 500, diingatkan = true))
        val viewModel = buka(1)
        viewModel.ubahIsian(viewModel.isian.copy(tenggat = 9_000))
        viewModel.simpan()

        assertFalse(dao.ambil(1)!!.diingatkan)
    }

    @Test
    fun selesaiLewatNotifikasiTidakTertimpa() = runTest {
        dao.simpan(Tugas(judul = "Bayar listrik"))
        val viewModel = buka(1)
        repository.ubahSelesai(1, selesai = true)
        viewModel.ubahIsian(viewModel.isian.copy(catatan = "Rp150.000"))
        viewModel.simpan()

        assertTrue(dao.ambil(1)!!.selesai)
    }

    @Test
    fun layarDitutupKalauTugasnyaSudahTidakAda() = runTest {
        assertTrue(buka(99).tutup)
    }

    @Test
    fun perubahanDikenali() = runTest {
        dao.simpan(Tugas(judul = "Bayar listrik"))
        val viewModel = buka(1)
        assertFalse(viewModel.berubah)
        viewModel.ubahIsian(viewModel.isian.copy(judul = "Bayar air"))
        assertTrue(viewModel.berubah)
        viewModel.ubahIsian(viewModel.isian.copy(judul = "Bayar listrik"))
        assertFalse(viewModel.berubah)
    }
}
