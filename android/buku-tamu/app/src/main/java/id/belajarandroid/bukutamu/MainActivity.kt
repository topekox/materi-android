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
    private val viewModel: KoneksiViewModel by viewModels { KoneksiViewModel.Factory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BukuTamuTheme {
                val keadaan by viewModel.keadaan.collectAsStateWithLifecycle()
                LayarKoneksi(
                    idProyek = idProyekFirebase(),
                    keadaan = keadaan,
                    saatPeriksa = viewModel::periksa
                )
            }
        }
    }
}
