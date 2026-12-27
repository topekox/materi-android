package id.belajarandroid.bukutamu

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.belajarandroid.bukutamu.ui.theme.BukuTamuTheme

class MainActivity : ComponentActivity() {
    private val akun: AkunViewModel by viewModels { AkunViewModel.Factory }
    private val pesan: PesanViewModel by viewModels { PesanViewModel.Factory }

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
        val keadaan by pesan.keadaan.collectAsStateWithLifecycle()
        val tersambung by pesan.tersambung.collectAsStateWithLifecycle()

        LayarPesan(
            pengguna = pengguna,
            keadaan = keadaan,
            tersambung = tersambung,
            tulisan = pesan.tulisan,
            info = pesan.info,
            saatUbahTulisan = pesan::ubahTulisan,
            saatKirim = pesan::kirim,
            saatHapus = pesan::hapus,
            saatCobaLagi = pesan::cobaLagi,
            saatInfoTampil = pesan::infoSudahTampil,
            saatKeluar = akun::keluar
        )
    }
}
