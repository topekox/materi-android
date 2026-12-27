package id.belajarandroid.bukutamu

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.belajarandroid.bukutamu.ui.theme.BukuTamuTheme

class MainActivity : ComponentActivity() {
    private val akun: AkunViewModel by viewModels { AkunViewModel.Factory }
    private val foto: FotoViewModel by viewModels { FotoViewModel.Factory }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BukuTamuTheme {
                val pengguna by akun.pengguna.collectAsStateWithLifecycle()

                when (val aktif = pengguna) {
                    null -> LayarAkun(
                        keadaan = akun.keadaan,
                        saatUbahIsian = akun::ubahIsian,
                        saatKirim = akun::kirim,
                        saatLupaSandi = akun::lupaSandi,
                        saatGantiMode = akun::gantiMode
                    )
                    else -> Beranda(pengguna = aktif)
                }
            }
        }
    }

    @Composable
    private fun Beranda(pengguna: Pengguna) {
        val pemilihFoto = rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
            val pembaca = applicationContext.contentResolver
            // null berarti pengguna menutup pemilih tanpa memilih foto.
            if (uri != null) foto.ganti { pembaca.kecilkanFoto(uri) }
        }

        LayarBeranda(
            pengguna = pengguna,
            keadaan = foto.keadaan,
            saatPilihFoto = {
                pemilihFoto.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly))
            },
            saatHapusFoto = { foto.hapus() },
            saatKeluar = akun::keluar
        )
    }
}
