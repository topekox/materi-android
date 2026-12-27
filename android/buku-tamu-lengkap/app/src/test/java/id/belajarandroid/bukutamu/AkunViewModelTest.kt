package id.belajarandroid.bukutamu

import com.google.firebase.FirebaseException
import com.google.firebase.FirebaseNetworkException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

private class RepositoryPalsu : AkunRepository {
    override val pengguna = MutableStateFlow<Pengguna?>(null)
    val panggilan = mutableListOf<String>()
    var kesalahan: FirebaseException? = null
    var tahan: CompletableDeferred<Unit>? = null

    private suspend fun catat(panggilan: String) {
        this.panggilan += panggilan
        tahan?.await()
        kesalahan?.let { throw it }
    }

    override suspend fun daftar(nama: String, email: String, sandi: String) {
        catat("daftar $nama $email")
        pengguna.value = Pengguna(id = "1", nama = nama, email = email)
    }

    override suspend fun masuk(email: String, sandi: String) {
        catat("masuk $email")
        pengguna.value = Pengguna(id = "1", nama = "Ani", email = email)
    }

    override suspend fun kirimResetSandi(email: String) = catat("reset $email")

    override fun keluar() {
        pengguna.value = null
    }
    override suspend fun periksaSandi(sandi: String) = Unit
    override suspend fun hapusAkun() = Unit
}

class AkunViewModelTest {
    @get:Rule
    val aturan = AturanMain()

    private val repository = RepositoryPalsu()
    private val viewModel by lazy { AkunViewModel(repository) }
    private val isian = IsianAkun(email = " ani@example.com ", sandi = "contoh-saja")

    @Test
    fun isianKosongTidakDikirim() {
        viewModel.kirim()
        assertTrue(viewModel.keadaan.sudahDikirim)
        assertEquals(emptyList<String>(), repository.panggilan)
    }

    @Test
    fun masukMenghapusSandiDariLayar() {
        viewModel.ubahIsian(isian)
        viewModel.kirim()
        assertEquals(listOf("masuk ani@example.com"), repository.panggilan)
        assertEquals("ani@example.com", viewModel.pengguna.value?.email)
        assertEquals(KeadaanAkun(), viewModel.keadaan)
    }

    @Test
    fun mendaftarMembutuhkanNamaDanSandiPanjang() {
        viewModel.gantiMode()
        viewModel.ubahIsian(isian.copy(mendaftar = true, sandi = "pendek"))
        viewModel.kirim()
        assertEquals("Isi namamu", viewModel.keadaan.isian.kesalahanNama)
        assertEquals("Minimal 8 karakter", viewModel.keadaan.isian.kesalahanSandi)

        viewModel.ubahIsian(viewModel.keadaan.isian.copy(nama = "Ani", sandi = "contoh-saja"))
        viewModel.kirim()
        assertEquals(listOf("daftar Ani ani@example.com"), repository.panggilan)
    }

    @Test
    fun kegagalanMempertahankanIsian() {
        repository.kesalahan = FirebaseNetworkException("x")
        viewModel.ubahIsian(isian)
        viewModel.kirim()
        assertEquals("Tidak bisa terhubung. Periksa internet.", viewModel.keadaan.pesan)
        assertEquals(isian, viewModel.keadaan.isian)
        assertFalse(viewModel.keadaan.sedangProses)
        assertNull(viewModel.pengguna.value)
    }

    @Test
    fun ketukanBerulangHanyaSatuPermintaan() {
        repository.tahan = CompletableDeferred()
        viewModel.ubahIsian(isian)
        repeat(5) { viewModel.kirim() }
        assertTrue(viewModel.keadaan.sedangProses)
        assertEquals(1, repository.panggilan.size)
    }

    @Test
    fun lupaSandiMembutuhkanEmail() {
        viewModel.lupaSandi()
        assertEquals(emptyList<String>(), repository.panggilan)

        viewModel.ubahIsian(isian)
        viewModel.lupaSandi()
        assertEquals(listOf("reset ani@example.com"), repository.panggilan)
        assertEquals(
            "Kalau email itu terdaftar, petunjuknya sudah dikirim.",
            viewModel.keadaan.pesan
        )
    }
}
