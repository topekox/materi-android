package id.belajarandroid.kalkulator

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import id.belajarandroid.kalkulator.ui.theme.KalkulatorTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // null berarti mengikuti tema HP.
            var pilihanGelap by rememberSaveable { mutableStateOf<Boolean?>(null) }
            val gelap = pilihanGelap ?: isSystemInDarkTheme()

            LaunchedEffect(gelap) {
                val gaya = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { gelap }
                enableEdgeToEdge(statusBarStyle = gaya, navigationBarStyle = gaya)
            }

            KalkulatorTheme(darkTheme = gelap) {
                LayarKalkulator(saatGantiTema = { pilihanGelap = !gelap })
            }
        }
    }
}
