package id.belajarandroid.tugas

import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@HiltAndroidTest
@RunWith(AndroidJUnit4::class)
class AlurTugasTest {
    @get:Rule(order = 0)
    val hilt = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val layar = createAndroidComposeRule<MainActivity>()

    @Test
    fun menambahMenyelesaikanMenghapusLaluMengurungkan() {
        layar.onNodeWithContentDescription("Tambah tugas").performClick()
        layar.onNodeWithText("Judul").performTextInput("Bayar listrik")
        layar.onNodeWithText("Simpan").performClick()

        tunggu("Tanpa tenggat")
        layar.onNodeWithContentDescription("Selesai: Bayar listrik").performClick()
        tunggu("Selesai")
        layar.onNodeWithContentDescription("Selesai: Bayar listrik").assertIsOn()

        layar.onNodeWithText("Bayar listrik").performClick()
        layar.onNodeWithContentDescription("Hapus tugas").performClick()
        tunggu("Urungkan")
        layar.onNodeWithText("Bayar listrik").assertDoesNotExist()

        layar.onNodeWithText("Urungkan").performClick()
        tunggu("Bayar listrik")
    }

    private fun tunggu(teks: String) = layar.waitUntil(5_000) {
        layar.onAllNodes(hasText(teks)).fetchSemanticsNodes().isNotEmpty()
    }
}
