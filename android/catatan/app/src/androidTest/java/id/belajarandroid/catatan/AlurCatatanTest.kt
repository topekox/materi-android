package id.belajarandroid.catatan

import androidx.compose.ui.test.assertIsDisplayed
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
class AlurCatatanTest {
    @get:Rule(order = 0)
    val hilt = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val layar = createAndroidComposeRule<MainActivity>()

    @Test
    fun menulisMenghapusLaluMengurungkan() {
        layar.onNodeWithContentDescription("Tambah catatan").performClick()
        layar.onNodeWithText("Judul").performTextInput("Belanja")
        layar.onNodeWithText("Tulis di sini").performTextInput("Telur dan beras")
        layar.onNodeWithContentDescription("Kembali").performClick()

        tunggu("Belanja")
        layar.onNodeWithText("Belanja").performClick()
        layar.onNodeWithContentDescription("Hapus catatan").performClick()

        tunggu("Urungkan")
        layar.onNodeWithText("Belanja").assertDoesNotExist()
        layar.onNodeWithText("Urungkan").performClick()

        tunggu("Belanja")
        layar.onNodeWithText("Telur dan beras").assertIsDisplayed()
    }

    private fun tunggu(teks: String) = layar.waitUntil(5_000) {
        layar.onAllNodes(hasText(teks)).fetchSemanticsNodes().isNotEmpty()
    }
}
