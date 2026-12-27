package id.belajarandroid.kalkulator

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test

class KalkulatorLayarTest {
    @get:Rule
    val layar = createAndroidComposeRule<MainActivity>()

    private fun tekan(vararg tombol: String) {
        for (nama in tombol) layar.onNodeWithContentDescription(nama).performClick()
    }

    @Test
    fun menghitungDanMencatatRiwayat() {
        tekan("2", "Tambah", "3", "Kali", "4", "Sama dengan")

        layar.onNodeWithText("14").assertIsDisplayed()
        layar.onNodeWithText("2 + 3 × 4 = 14").assertIsDisplayed()
    }

    @Test
    fun bagiNolMenampilkanPesan() {
        tekan("8", "Bagi", "0", "Sama dengan")

        layar.onNodeWithText("Tidak bisa dibagi nol").assertIsDisplayed()
    }

    @Test
    fun hitunganTetapAdaSetelahLayarDibuatUlang() {
        tekan("1", "2", "Tambah", "3")

        layar.activityRule.scenario.recreate()

        layar.onNodeWithText("12 + 3").assertIsDisplayed()
    }

    @Test
    fun dialogTentangMenampilkanVersi() {
        tekan("Tentang aplikasi")

        layar.onNodeWithText("Versi ${BuildConfig.VERSION_NAME}").assertIsDisplayed()

        layar.onNodeWithText("Tutup").performClick()
        layar.onNodeWithText("Tentang Kalkulator").assertDoesNotExist()
    }
}
