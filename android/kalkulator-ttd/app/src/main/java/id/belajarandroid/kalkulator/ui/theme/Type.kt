package id.belajarandroid.kalkulator.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.FontWeight

private val bawaan = Typography()

val Typography = Typography(
    displayLarge = bawaan.displayLarge.copy(fontWeight = FontWeight.Light),
    titleLarge = bawaan.titleLarge.copy(fontWeight = FontWeight.SemiBold)
)
