package id.belajarandroid.kalkulator

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class PapanTombolTest {
    @get:Rule
    val layar = createComposeRule()

    @Test
    fun tombolMengirimIsiYangBenar() {
        val ditekan = mutableListOf<Tombol>()
        layar.setContent {
            PapanTombol(saatDitekan = { ditekan += it })
        }

        layar.onNodeWithContentDescription("7").performClick()
        layar.onNodeWithContentDescription("Koma").performClick()
        layar.onNodeWithContentDescription("Bagi").performClick()

        assertEquals(listOf(Tombol.Angka('7'), Tombol.Koma, Tombol.Operator('÷')), ditekan)
    }
}
