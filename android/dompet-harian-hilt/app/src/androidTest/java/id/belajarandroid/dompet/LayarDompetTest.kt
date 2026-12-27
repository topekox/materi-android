package id.belajarandroid.dompet

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import javax.inject.Inject
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class LayarDompetTest {
    @get:Rule(order = 0)
    val hilt = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val layar = createAndroidComposeRule<MainActivity>()

    @Inject
    lateinit var repository: DompetRepository

    @Before
    fun siapkan() = hilt.inject()

    @Test
    fun hapusLaluUrungkanDariLayar() {
        runBlocking {
            repository.simpan(
                Pengeluaran(0, "Bensin", 30_000, System.currentTimeMillis(), kategoriId = 2)
            )
        }
        tunggu("Bensin")

        layar.onNodeWithContentDescription("Hapus Bensin").performClick()
        tunggu("Bensin dihapus")
        layar.onNodeWithText("Bensin").assertDoesNotExist()

        layar.onNodeWithText("Urungkan").performClick()
        tunggu("Bensin")
        layar.onNodeWithText("Bensin").assertIsDisplayed()
    }

    /** Database bekerja di latar belakang, jadi hasilnya tidak langsung tampil. */
    private fun tunggu(teks: String) = layar.waitUntil(5_000) {
        layar.onAllNodes(hasText(teks)).fetchSemanticsNodes().isNotEmpty()
    }
}
