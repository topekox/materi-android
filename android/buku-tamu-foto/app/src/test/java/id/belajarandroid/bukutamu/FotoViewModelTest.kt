package id.belajarandroid.bukutamu

import com.google.firebase.FirebaseException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

private val ani = Pengguna(id = "ani", nama = "Ani", email = "ani@example.com")
private val budi = Pengguna(id = "budi", nama = "Budi", email = "budi@example.com")

private class AkunPalsu : AkunRepository {
    override val pengguna = MutableStateFlow<Pengguna?>(ani)
    override suspend fun daftar(nama: String, email: String, sandi: String) = Unit
    override suspend fun masuk(email: String, sandi: String) = Unit
    override suspend fun kirimResetSandi(email: String) = Unit
    override fun keluar() {
        pengguna.value = null
    }
}

private class FotoPalsu : FotoRepository {
    val isi = mutableMapOf<String, ByteArray>()
    var kesalahan: FirebaseException? = null
    var tahan: CompletableDeferred<Unit>? = null

    override suspend fun ambil(uid: String): ByteArray? {
        periksa()
        return isi[uid]
    }

    override suspend fun unggah(uid: String, jpeg: ByteArray) {
        periksa()
        isi[uid] = jpeg
    }

    override suspend fun hapus(uid: String) {
        periksa()
        isi -= uid
    }

    private suspend fun periksa() {
        tahan?.await()
        kesalahan?.let { throw it }
    }
}

class FotoViewModelTest {
    @get:Rule
    val aturan = AturanMain()

    private val akun = AkunPalsu()
    private val repository = FotoPalsu()
    private val viewModel by lazy { FotoViewModel(akun, repository) }
    private val jpeg = byteArrayOf(1, 2, 3)

    @Test
    fun fotoLamaDimuatSaatDibuka() {
        repository.isi["ani"] = jpeg
        assertSame(jpeg, viewModel.keadaan.foto?.data)
        assertFalse(viewModel.keadaan.sedangProses)
    }

    @Test
    fun mengunggahLaluMenghapus() {
        viewModel.ganti { jpeg }
        assertSame(jpeg, repository.isi["ani"])
        assertSame(jpeg, viewModel.keadaan.foto?.data)

        viewModel.hapus()
        assertTrue(repository.isi.isEmpty())
        assertNull(viewModel.keadaan.foto)
    }

    @Test
    fun gagalMengunggahMempertahankanFotoLama() {
        repository.isi["ani"] = jpeg
        viewModel.muat()
        repository.kesalahan = FirebaseException("x")
        viewModel.ganti { byteArrayOf(9) }
        assertSame(jpeg, viewModel.keadaan.foto?.data)
        assertEquals("Foto gagal diunggah.", viewModel.keadaan.pesan)
    }

    @Test
    fun fileRusakTidakDiunggah() {
        viewModel.ganti { null }
        assertTrue(repository.isi.isEmpty())
        assertEquals("File itu tidak bisa dibuka sebagai foto.", viewModel.keadaan.pesan)
    }

    @Test
    fun fotoTidakTertukarSaatBergantiPengguna() {
        repository.isi["ani"] = jpeg
        assertSame(jpeg, viewModel.keadaan.foto?.data)

        repository.tahan = CompletableDeferred()
        viewModel.ganti { byteArrayOf(9) }
        akun.keluar()
        repository.tahan = null
        akun.pengguna.value = budi
        assertNull(viewModel.keadaan.foto)
        assertFalse(viewModel.keadaan.sedangProses)
    }
}
