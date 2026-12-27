package id.belajarandroid.bukutamu

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.belajarandroid.bukutamu.ui.theme.BukuTamuTheme

class MainActivity : ComponentActivity() {
    private val akun: AkunViewModel by viewModels { AkunViewModel.Factory }
    private val pesan: PesanViewModel by viewModels { PesanViewModel.Factory }
    private val pengumuman: PengumumanViewModel by viewModels { PengumumanViewModel.Factory }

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

    override fun onResume() {
        super.onResume()
        pengumuman.perbaruiIzin(bolehNotifikasi())
    }

    @Composable
    private fun Beranda(pengguna: Pengguna) {
        val keadaan by pesan.keadaan.collectAsStateWithLifecycle()
        val tersambung by pesan.tersambung.collectAsStateWithLifecycle()
        val pengumumanAktif by pengumuman.aktif.collectAsStateWithLifecycle()

        val mintaIzin = rememberLauncherForActivityResult(RequestPermission()) { diizinkan ->
            pengumuman.nyalakan(diizinkan)
        }

        LayarPesan(
            pengguna = pengguna,
            keadaan = keadaan,
            tersambung = tersambung,
            tulisan = pesan.tulisan,
            info = pesan.info ?: pengumuman.info,
            pengumumanAktif = pengumumanAktif,
            saatUbahTulisan = pesan::ubahTulisan,
            saatKirim = pesan::kirim,
            saatHapus = pesan::hapus,
            saatCobaLagi = pesan::cobaLagi,
            saatInfoTampil = {
                if (pesan.info != null) pesan.infoSudahTampil() else pengumuman.infoSudahTampil()
            },
            saatUbahPengumuman = {
                when {
                    pengumumanAktif -> pengumuman.matikan()
                    bolehNotifikasi() -> pengumuman.nyalakan(true)
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU ->
                        mintaIzin.launch(Manifest.permission.POST_NOTIFICATIONS)
                    else -> pengumuman.nyalakan(false)
                }
            },
            saatKeluar = akun::keluar
        )
    }
}
