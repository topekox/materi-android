package id.belajarandroid.bukutamu

import com.google.firebase.database.DatabaseException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

private val ani = Pengguna(id = "1", nama = "Ani", email = "ani@example.com")
private val salam = Pesan("a", "2", "Budi", "Halo!", 0)

private class AkunPalsu : AkunRepository {
    override val pengguna = MutableStateFlow<Pengguna?>(ani)
    override suspend fun daftar(nama: String, email: String, sandi: String) = Unit
    override suspend fun masuk(email: String, sandi: String) = Unit
    override suspend fun kirimResetSandi(email: String) = Unit
    override fun keluar() {
        pengguna.value = null
    }
    override suspend fun periksaSandi(sandi: String) = Unit
    override suspend fun hapusAkun() = Unit
}

private class PesanPalsu : PesanRepository {
    val isi = MutableStateFlow(listOf(salam))
    val panggilan = mutableListOf<String>()
    var kesalahan: DatabaseException? = null
    var tahan: CompletableDeferred<Unit>? = null

    override val tersambung = MutableStateFlow(true)
    override val pesan: Flow<List<Pesan>> = flow {
        kesalahan?.let { throw it }
        emitAll(isi)
    }

    override suspend fun kirim(penulis: Pengguna, isi: String) = catat("${penulis.nama}: $isi")
    override suspend fun hapus(id: String) = catat("hapus $id")
    override suspend fun hapusSemuaMilik(uid: String) = catat("hapus semua $uid")

    private suspend fun catat(panggilan: String) {
        this.panggilan += panggilan
        tahan?.await()
        kesalahan?.let { throw it }
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class PesanViewModelTest {
    @get:Rule
    val aturan = AturanMain()

    private val akun = AkunPalsu()
    private val repository = PesanPalsu()
    private val viewModel by lazy { PesanViewModel(akun, repository) }

    /** StateFlow baru bekerja kalau ada yang mengamatinya, seperti layar. */
    private fun TestScope.amati() {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.keadaan.collect {}
        }
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.tersambung.collect {}
        }
    }

    @Test
    fun pesanBaruLangsungTampil() = runTest {
        amati()
        assertEquals(KeadaanPesan.Ada(listOf(salam)), viewModel.keadaan.value)

        val balasan = salam.copy(id = "b", isi = "Apa kabar?")
        repository.isi.value += balasan
        assertEquals(KeadaanPesan.Ada(listOf(salam, balasan)), viewModel.keadaan.value)
    }

    @Test
    fun ditolakLaluCobaLagi() = runTest {
        repository.kesalahan = DatabaseException("x")
        amati()
        assertEquals(KeadaanPesan.Gagal, viewModel.keadaan.value)

        repository.kesalahan = null
        viewModel.cobaLagi()
        assertEquals(KeadaanPesan.Ada(listOf(salam)), viewModel.keadaan.value)
    }

    @Test
    fun kolomKosongSebelumServerMenjawab() {
        repository.tahan = CompletableDeferred()
        viewModel.ubahTulisan("  Halo semua ")
        viewModel.kirim()
        assertEquals(listOf("Ani: Halo semua"), repository.panggilan)
        assertEquals("", viewModel.tulisan)
    }

    @Test
    fun pesanKosongTidakDikirim() {
        viewModel.ubahTulisan("   ")
        viewModel.kirim()
        assertEquals(emptyList<String>(), repository.panggilan)
    }

    @Test
    fun gagalMengirimMengembalikanTulisan() {
        repository.kesalahan = DatabaseException("x")
        viewModel.ubahTulisan("Halo semua")
        viewModel.kirim()
        assertEquals("Halo semua", viewModel.tulisan)
        assertEquals("Pesan gagal dikirim.", viewModel.info)

        viewModel.infoSudahTampil()
        assertNull(viewModel.info)
    }

    @Test
    fun tulisanTerlaluPanjangDitolak() {
        viewModel.ubahTulisan("a".repeat(PANJANG_PESAN))
        viewModel.ubahTulisan("a".repeat(PANJANG_PESAN + 1))
        assertEquals(PANJANG_PESAN, viewModel.tulisan.length)
    }

    @Test
    fun terputusSebentarTidakDitampilkan() = runTest(aturan.dispatcher) {
        amati()
        repository.tersambung.value = false
        advanceTimeBy(2_000)
        assertTrue(viewModel.tersambung.value)
        advanceTimeBy(2_000)
        assertFalse(viewModel.tersambung.value)
        repository.tersambung.value = true
        assertTrue(viewModel.tersambung.value)
    }

    @Test
    fun keluarMengosongkanLayar() = runTest {
        amati()
        viewModel.ubahTulisan("Belum selesai")
        akun.keluar()
        assertEquals("", viewModel.tulisan)
        assertEquals(KeadaanPesan.Memuat, viewModel.keadaan.value)
    }
}
