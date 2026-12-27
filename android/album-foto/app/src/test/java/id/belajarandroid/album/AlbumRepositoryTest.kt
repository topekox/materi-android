package id.belajarandroid.album

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AlbumRepositoryTest {
    private val dao = FotoDaoPalsu()
    private val berkas = BerkasFotoPalsu()
    private val repository = AlbumRepositoryLokal(dao, berkas) { 1_000 }

    @Test
    fun fotoRusakTidakDicatat() = runTest {
        assertFalse(repository.tambah("rusak"))
        assertEquals(emptySet<String>(), dao.isi.value.keys)
    }

    @Test
    fun fileBaruDihapusSetelahDibersihkan() = runTest {
        repository.tambah("a")
        val foto = dao.isi.value.values.single()

        repository.hapus(foto)
        assertEquals("masih bisa diurungkan", setOf(foto.id), berkas.file)

        repository.bersihkan()
        assertEquals(emptySet<String>(), berkas.file)
    }

    @Test
    fun fotoYangDikembalikanTidakIkutDibersihkan() = runTest {
        repository.tambah("a")
        val foto = dao.isi.value.values.single()

        repository.hapus(foto)
        repository.kembalikan(foto)
        repository.bersihkan()
        assertEquals(setOf(foto.id), berkas.file)
    }

    @Test
    fun fotoYangSedangDisalinTidakIkutDibersihkan() = runTest {
        berkas.tahan = CompletableDeferred()
        launch { repository.tambah("a") }
        runCurrent() // Filenya sudah ada, catatannya belum.
        launch { repository.bersihkan() }
        runCurrent()

        berkas.tahan?.complete(Unit)
        runCurrent()
        assertTrue(berkas.file.isNotEmpty())
        assertEquals(dao.isi.value.keys, berkas.file)
    }
}
