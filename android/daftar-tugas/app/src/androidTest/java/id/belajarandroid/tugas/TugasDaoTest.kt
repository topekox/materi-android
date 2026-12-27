package id.belajarandroid.tugas

import androidx.test.ext.junit.runners.AndroidJUnit4
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import javax.inject.Inject
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Memeriksa SQL sungguhan, yang tidak terjangkau oleh TugasDaoPalsu. */
@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class TugasDaoTest {
    @get:Rule
    val hilt = HiltAndroidRule(this)

    @Inject
    lateinit var dao: TugasDao

    @Before
    fun siapkan() = hilt.inject()

    @Test
    fun tugasTanpaTenggatAdaDiBawah() = runTest {
        dao.simpan(Tugas(judul = "bebas"))
        dao.simpan(Tugas(judul = "jauh", tenggat = 9_000))
        dao.simpan(Tugas(judul = "dekat", tenggat = 5_000))
        assertEquals(listOf("dekat", "jauh", "bebas"), dao.semua().first().map { it.judul })
    }

    @Test
    fun penandaHanyaBerhasilSekali() = runTest {
        val id = dao.simpan(Tugas(judul = "Bayar listrik", tenggat = 5_000))
        assertEquals(0, dao.tandaiDiingatkan(id, sekarang = 4_999))
        assertEquals(1, dao.tandaiDiingatkan(id, sekarang = 5_000))
        assertEquals(0, dao.tandaiDiingatkan(id, sekarang = 5_001))
        assertEquals(emptyList<Tugas>(), dao.perluDiingatkan())
    }

    @Test
    fun yangSelesaiAtauTanpaTenggatTidakDiingatkan() = runTest {
        val selesai = dao.simpan(Tugas(judul = "selesai", tenggat = 5_000, selesai = true))
        val bebas = dao.simpan(Tugas(judul = "bebas"))
        assertEquals(0, dao.tandaiDiingatkan(selesai, sekarang = 6_000))
        assertEquals(0, dao.tandaiDiingatkan(bebas, sekarang = 6_000))
        assertEquals(emptyList<Tugas>(), dao.perluDiingatkan())
    }
}
