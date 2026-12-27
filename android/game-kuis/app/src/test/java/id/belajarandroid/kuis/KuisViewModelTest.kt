package id.belajarandroid.kuis

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class KuisViewModelTest {
    @get:Rule
    val aturan = AturanMain()

    private val waktu get() = aturan.dispatcher.scheduler
    private val repository = KuisRepositoryPalsu()
    private val viewModel by lazy {
        KuisViewModel(AkunRepositoryPalsu(), repository) { waktu.currentTime }
    }
    private val permainan get() = (viewModel.keadaan as KeadaanKuis.Bermain).permainan

    private fun maju(milidetik: Long) {
        waktu.advanceTimeBy(milidetik)
        waktu.runCurrent()
    }

    private fun jawabBenar() = viewModel.jawab(checkNotNull(permainan.soalSekarang).kunci)

    private fun mainkanSampaiSelesai() = repeat(JUMLAH_SOAL) {
        jawabBenar()
        viewModel.lanjut()
    }

    @Test
    fun jawabanCepatMendapatBonus() {
        viewModel
        maju(4_000)
        jawabBenar()
        assertEquals(100 + 5 * 11, permainan.skor)
    }

    @Test
    fun waktuHabisDihitungSalah() {
        viewModel
        maju(WAKTU_PER_SOAL - 100)
        assertNull(permainan.jawabanSekarang)
        maju(100)
        assertEquals(Jawaban(pilihan = null, nilai = 0), permainan.jawabanSekarang)
    }

    @Test
    fun timerBerhentiSetelahDijawab() {
        viewModel
        maju(3_000)
        jawabBenar()
        val sisa = viewModel.sisaWaktu
        maju(60_000)
        assertEquals(sisa, viewModel.sisaWaktu)
        assertEquals(1, permainan.jawaban.size)
    }

    @Test
    fun soalBerikutnyaMendapatWaktuPenuh() {
        viewModel
        maju(10_000)
        jawabBenar()
        viewModel.lanjut()
        assertEquals(WAKTU_PER_SOAL, viewModel.sisaWaktu)
        maju(WAKTU_PER_SOAL - 100)
        assertNull(permainan.jawabanSekarang)
    }

    @Test
    fun rekorLamaTidakTurun() {
        repository.terbaik = 1_750
        viewModel
        maju(1_000)
        mainkanSampaiSelesai()
        val selesai = viewModel.keadaan as KeadaanKuis.Selesai
        assertTrue(selesai.permainan.skor < 1_750)
        assertEquals(Penyimpanan.Berhasil(terbaik = 1_750), selesai.penyimpanan)
    }

    @Test
    fun skorBisaDisimpanLagiSetelahTerputus() {
        viewModel
        repository.terputus = true
        mainkanSampaiSelesai()
        val gagal = viewModel.keadaan as KeadaanKuis.Selesai
        assertEquals(Penyimpanan.Gagal, gagal.penyimpanan)

        repository.terputus = false
        viewModel.cobaSimpanLagi()
        val berhasil = viewModel.keadaan as KeadaanKuis.Selesai
        assertEquals(Penyimpanan.Berhasil(gagal.permainan.skor), berhasil.penyimpanan)
    }

    @Test
    fun rondeBaruTidakDitimpaPenyimpananYangLambat() {
        viewModel
        repository.tahanSimpan = CompletableDeferred()
        mainkanSampaiSelesai()
        viewModel.mulai()
        repository.tahanSimpan?.complete(Unit)
        assertTrue(viewModel.keadaan is KeadaanKuis.Bermain)
    }

    @Test
    fun soalGagalDibacaLaluCobaLagi() {
        repository.terputus = true
        assertTrue(viewModel.keadaan is KeadaanKuis.Gagal)
        repository.terputus = false
        viewModel.mulai()
        assertEquals(JUMLAH_SOAL, permainan.soal.size)
    }
}
