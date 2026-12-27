package id.belajarandroid.bukutamu

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import id.belajarandroid.bukutamu.ui.theme.BukuTamuTheme

class MainActivity : ComponentActivity() {
    private val akun: AkunViewModel by viewModels { AkunViewModel.Factory }
    private val pengumuman: PengumumanViewModel by viewModels { PengumumanViewModel.Factory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BukuTamuTheme {
                AplikasiUtama(akun = akun, pengumuman = pengumuman)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        pengumuman.perbaruiIzin(bolehNotifikasi())
    }
}
