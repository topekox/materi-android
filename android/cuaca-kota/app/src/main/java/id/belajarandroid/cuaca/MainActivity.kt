package id.belajarandroid.cuaca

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
import id.belajarandroid.cuaca.ui.theme.CuacaKotaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var tema by rememberSaveable { mutableStateOf(PilihanTema.SISTEM) }
            var warnaDinamis by rememberSaveable { mutableStateOf(false) }
            var dialogTerbuka by rememberSaveable { mutableStateOf(false) }

            val gelap = when (tema) {
                PilihanTema.SISTEM -> isSystemInDarkTheme()
                PilihanTema.TERANG -> false
                PilihanTema.GELAP -> true
            }

            // Warna ikon status bar mengikuti tema aplikasi, bukan tema HP.
            LaunchedEffect(gelap) {
                val gaya = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { gelap }
                enableEdgeToEdge(statusBarStyle = gaya, navigationBarStyle = gaya)
            }

            CuacaKotaTheme(darkTheme = gelap, dynamicColor = warnaDinamis) {
                LayarCuaca(saatBukaTema = { dialogTerbuka = true })
                if (dialogTerbuka) {
                    DialogTema(
                        tema = tema,
                        warnaDinamis = warnaDinamis,
                        saatTema = { tema = it },
                        saatWarnaDinamis = { warnaDinamis = it },
                        saatTutup = { dialogTerbuka = false }
                    )
                }
            }
        }
    }
}
