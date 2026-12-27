package id.belajarandroid.bukutamu

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.belajarandroid.bukutamu.ui.theme.BukuTamuTheme

class MainActivity : ComponentActivity() {
    private val viewModel: AkunViewModel by viewModels { AkunViewModel.Factory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BukuTamuTheme {
                val pengguna by viewModel.pengguna.collectAsStateWithLifecycle()

                when (val aktif = pengguna) {
                    null -> LayarAkun(
                        keadaan = viewModel.keadaan,
                        saatUbahIsian = viewModel::ubahIsian,
                        saatKirim = viewModel::kirim,
                        saatLupaSandi = viewModel::lupaSandi,
                        saatGantiMode = viewModel::gantiMode
                    )
                    else -> LayarBeranda(pengguna = aktif, saatKeluar = viewModel::keluar)
                }
            }
        }
    }
}
