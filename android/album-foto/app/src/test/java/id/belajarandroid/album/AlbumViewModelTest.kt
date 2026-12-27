package id.belajarandroid.album

import kotlinx.coroutines.CompletableDeferred
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class AlbumViewModelTest {
    @get:Rule
    val aturan = AturanMain()

    private val dao = FotoDaoPalsu()
    private val berkas = BerkasFotoPalsu()
    private val viewModel by lazy {
        AlbumViewModel(AlbumRepositoryLokal(dao, berkas) { 1_000 })
    }

    @Test
    fun satuFotoRusakTidakMenggagalkanYangLain() {
        var selesai = false
        viewModel.tambah(listOf("a", "rusak", "b")) { selesai = true }

        assertEquals(2, dao.isi.value.size)
        assertEquals(Info.GagalDitambah(1), viewModel.info)
        assertNull(viewModel.kemajuan)
        assertTrue(selesai)
    }

    @Test
    fun kemajuanTampilSelamaMenyalin() {
        berkas.tahan = CompletableDeferred()
        viewModel.tambah(listOf("a", "b"))
        assertEquals(Kemajuan(0, 2), viewModel.kemajuan)

        berkas.tahan?.complete(Unit)
        assertNull(viewModel.kemajuan)
    }

    @Test
    fun hapusLaluUrungkan() {
        viewModel.tambah(listOf("a"))
        val foto = dao.isi.value.values.single()

        viewModel.hapus(foto)
        assertEquals(Info.Terhapus(foto), viewModel.info)
        assertEquals(1, berkas.file.size)

        viewModel.urungkanHapus(foto)
        assertEquals(foto, dao.isi.value.values.single())
        assertEquals(1, berkas.file.size)
    }

    @Test
    fun fileHilangSetelahPesannyaHilang() {
        viewModel.tambah(listOf("a"))
        viewModel.hapus(dao.isi.value.values.single())
        viewModel.infoSudahTampil()
        assertEquals(emptySet<String>(), berkas.file)
    }
}
