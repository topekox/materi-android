package id.belajarandroid.bukutamu

import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.database.DatabaseException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** Mencatat urutan panggilan ke ketiga repository. */
private class Catatan {
    val urutan = mutableListOf<String>()
    var gagalSaat: Pair<String, Exception>? = null
    var tahanSaat: String? = null

    suspend fun catat(nama: String) {
        urutan += nama
        if (tahanSaat == nama) awaitCancellation()
        gagalSaat?.let { (saat, kesalahan) -> if (saat == nama) throw kesalahan }
    }
}

private class AkunPencatat(private val catatan: Catatan) : AkunRepository {
    override val pengguna = MutableStateFlow<Pengguna?>(Pengguna("1", "Ani", "ani@example.com"))
    override suspend fun daftar(nama: String, email: String, sandi: String) = Unit
    override suspend fun masuk(email: String, sandi: String) = Unit
    override suspend fun kirimResetSandi(email: String) = Unit
    override fun keluar() = Unit
    override suspend fun periksaSandi(sandi: String) = catatan.catat("sandi")
    override suspend fun hapusAkun() = catatan.catat("akun")
}

private class PesanPencatat(private val catatan: Catatan) : PesanRepository {
    override val pesan: Flow<List<Pesan>> = emptyFlow()
    override val tersambung: Flow<Boolean> = emptyFlow()
    override suspend fun kirim(penulis: Pengguna, isi: String) = Unit
    override suspend fun hapus(id: String) = Unit
    override suspend fun hapusSemuaMilik(uid: String) = catatan.catat("pesan $uid")
}

private class PengumumanPencatat(private val catatan: Catatan) : PengumumanRepository {
    override val aktif: Flow<Boolean> = emptyFlow()
    override suspend fun ubah(aktif: Boolean) = catatan.catat("pengumuman $aktif")
    override suspend fun sinkronkan() = Unit
}

@OptIn(ExperimentalCoroutinesApi::class)
class ProfilViewModelTest {
    @get:Rule
    val aturan = AturanMain()

    private val catatan = Catatan()
    private val viewModel by lazy {
        ProfilViewModel(AkunPencatat(catatan), PesanPencatat(catatan), PengumumanPencatat(catatan))
    }

    @Test
    fun pesanDihapusSebelumAkun() {
        viewModel.hapusAkun("rahasia")
        assertEquals(
            listOf("sandi", "pesan 1", "pengumuman false", "akun"),
            catatan.urutan
        )
        assertEquals(KeadaanHapus(), viewModel.hapus)
    }

    @Test
    fun sandiSalahTidakMenghapusApaPun() {
        catatan.gagalSaat = "sandi" to FirebaseAuthInvalidCredentialsException("x", "x")
        viewModel.hapusAkun("salah")
        assertEquals(listOf("sandi"), catatan.urutan)
        assertEquals("Kata sandi salah.", viewModel.hapus.pesan)
    }

    @Test
    fun akunTetapAdaKalauPesanGagalDihapus() {
        catatan.gagalSaat = "pesan 1" to DatabaseException("x")
        viewModel.hapusAkun("rahasia")
        assertEquals(listOf("sandi", "pesan 1"), catatan.urutan)
        assertEquals("Pesanmu gagal dihapus. Coba lagi.", viewModel.hapus.pesan)
    }

    @Test
    fun dialogTidakBisaDitutupSaatMenghapus() {
        catatan.tahanSaat = "sandi"
        viewModel.hapusAkun("rahasia")
        viewModel.tutupDialog()
        assertTrue(viewModel.hapus.sedangProses)
        // Ketukan kedua diabaikan.
        viewModel.hapusAkun("rahasia")
        assertEquals(listOf("sandi"), catatan.urutan)
    }

    @Test
    fun berhentiMenungguKalauTerputus() = runTest(aturan.dispatcher) {
        catatan.tahanSaat = "pesan 1"
        viewModel.hapusAkun("rahasia")
        assertTrue(viewModel.hapus.sedangProses)

        advanceTimeBy(BATAS_TUNGGU + 1)
        assertEquals("Tidak bisa terhubung. Periksa internet.", viewModel.hapus.pesan)
        assertEquals(listOf("sandi", "pesan 1"), catatan.urutan)
    }

    @Test
    fun kegagalanLainDijelaskan() {
        catatan.gagalSaat = "akun" to FirebaseException("x")
        viewModel.hapusAkun("rahasia")
        assertEquals("Terjadi kesalahan. Coba lagi.", viewModel.hapus.pesan)
    }
}
