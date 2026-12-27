package id.belajarandroid.cuaca

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.belajarandroid.cuaca.ui.theme.CuacaKotaTheme

class MainActivity : ComponentActivity() {
    private val viewModel: PengaturanViewModel by viewModels { PengaturanViewModel.Factory }
    private val cuacaViewModel: CuacaViewModel by viewModels { CuacaViewModel.Factory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val pengaturan by viewModel.pengaturan.collectAsStateWithLifecycle()
            // Selama null, belum ada yang digambar, supaya temanya tidak berkedip.
            pengaturan?.let { AplikasiCuaca(it) }
        }
    }

    @Composable
    private fun AplikasiCuaca(pengaturan: Pengaturan) {
        val cuaca by cuacaViewModel.keadaan.collectAsStateWithLifecycle()
        // Setiap kali aplikasi tampil, data yang sudah lama diganti.
        LifecycleEventEffect(Lifecycle.Event.ON_START) {
            cuacaViewModel.segarkan(paksa = false)
        }

        var dialogTerbuka by rememberSaveable { mutableStateOf(false) }

        val gelap = when (pengaturan.tema) {
            PilihanTema.SISTEM -> isSystemInDarkTheme()
            PilihanTema.TERANG -> false
            PilihanTema.GELAP -> true
        }

        // Warna ikon status bar mengikuti tema aplikasi, bukan tema HP.
        LaunchedEffect(gelap) {
            val gaya = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { gelap }
            enableEdgeToEdge(statusBarStyle = gaya, navigationBarStyle = gaya)
        }

        CuacaKotaTheme(darkTheme = gelap, dynamicColor = pengaturan.warnaDinamis) {
            LayarCuaca(
                keadaan = cuaca,
                fahrenheit = pengaturan.fahrenheit,
                saatBukaTema = { dialogTerbuka = true },
                saatSegarkan = { cuacaViewModel.segarkan(paksa = true) },
                saatPesanSelesai = cuacaViewModel::pesanSelesai
            )
            if (dialogTerbuka) {
                DialogTema(
                    pengaturan = pengaturan,
                    saatTema = viewModel::ubahTema,
                    saatWarnaDinamis = viewModel::ubahWarnaDinamis,
                    saatFahrenheit = viewModel::ubahFahrenheit,
                    saatTutup = { dialogTerbuka = false }
                )
            }
        }
    }
}
