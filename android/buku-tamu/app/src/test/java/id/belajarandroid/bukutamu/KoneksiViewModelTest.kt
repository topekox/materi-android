package id.belajarandroid.bukutamu

import com.google.firebase.FirebaseException
import kotlinx.coroutines.CompletableDeferred
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class KoneksiViewModelTest {
    @get:Rule
    val aturan = AturanMain()

    private val jawaban = CompletableDeferred<Unit>()
    private var dipanggil = 0
    private val viewModel by lazy {
        KoneksiViewModel(
            hubungi = {
                dipanggil++
                jawaban.await()
            }
        )
    }

    @Test
    fun berhasilTerhubung() {
        assertEquals(KeadaanKoneksi.BELUM_DIPERIKSA, viewModel.keadaan.value)
        viewModel.periksa()
        assertEquals(KeadaanKoneksi.MEMERIKSA, viewModel.keadaan.value)
        jawaban.complete(Unit)
        assertEquals(KeadaanKoneksi.TERHUBUNG, viewModel.keadaan.value)
    }

    @Test
    fun kesalahanFirebaseMenjadiGagal() {
        viewModel.periksa()
        jawaban.completeExceptionally(FirebaseException("Server tidak menjawab"))
        assertEquals(KeadaanKoneksi.GAGAL, viewModel.keadaan.value)
    }

    @Test
    fun ketukanBerulangHanyaSatuPermintaan() {
        repeat(5) { viewModel.periksa() }
        assertEquals(1, dipanggil)
    }
}
