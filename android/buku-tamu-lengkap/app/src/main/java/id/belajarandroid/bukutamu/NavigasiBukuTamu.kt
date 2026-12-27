package id.belajarandroid.bukutamu

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.serialization.Serializable

@Serializable
data object RutePesan

@Serializable
data object RuteProfil

/** Layar yang tampil ditentukan oleh satu hal: sudah masuk atau belum. */
@Composable
fun AplikasiUtama(akun: AkunViewModel, pengumuman: PengumumanViewModel) {
    val pengguna by akun.pengguna.collectAsStateWithLifecycle()

    when (val aktif = pengguna) {
        null -> LayarAkun(
            keadaan = akun.keadaan,
            saatUbahIsian = akun::ubahIsian,
            saatKirim = akun::kirim,
            saatLupaSandi = akun::lupaSandi,
            saatGantiMode = akun::gantiMode
        )
        else -> NavigasiBukuTamu(
            pengguna = aktif,
            pengumuman = pengumuman,
            saatKeluar = akun::keluar
        )
    }
}

@Composable
private fun NavigasiBukuTamu(
    pengguna: Pengguna,
    pengumuman: PengumumanViewModel,
    saatKeluar: () -> Unit
) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = RutePesan) {
        composable<RutePesan> {
            HalamanPesan(
                pengguna = pengguna,
                saatBukaProfil = dropUnlessResumed { navController.navigate(RuteProfil) }
            )
        }
        composable<RuteProfil> {
            HalamanProfil(
                pengguna = pengguna,
                pengumuman = pengumuman,
                saatKembali = dropUnlessResumed { navController.popBackStack() },
                saatKeluar = saatKeluar
            )
        }
    }
}

@Composable
private fun HalamanPesan(pengguna: Pengguna, saatBukaProfil: () -> Unit) {
    val pesan: PesanViewModel = viewModel(factory = PesanViewModel.Factory)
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
        saatBukaProfil = saatBukaProfil
    )
}

@Composable
private fun HalamanProfil(
    pengguna: Pengguna,
    pengumuman: PengumumanViewModel,
    saatKembali: () -> Unit,
    saatKeluar: () -> Unit
) {
    val profil: ProfilViewModel = viewModel(factory = ProfilViewModel.Factory)
    val pengumumanAktif by pengumuman.aktif.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val mintaIzin = rememberLauncherForActivityResult(RequestPermission()) { diizinkan ->
        pengumuman.nyalakan(diizinkan)
    }

    LayarProfil(
        pengguna = pengguna,
        pengumumanAktif = pengumumanAktif,
        info = pengumuman.info,
        hapus = profil.hapus,
        saatKembali = saatKembali,
        saatUbahPengumuman = {
            when {
                pengumumanAktif -> pengumuman.matikan()
                context.bolehNotifikasi() -> pengumuman.nyalakan(true)
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU ->
                    mintaIzin.launch(Manifest.permission.POST_NOTIFICATIONS)
                else -> pengumuman.nyalakan(false)
            }
        },
        saatInfoTampil = pengumuman::infoSudahTampil,
        saatKeluar = saatKeluar,
        saatBukaHapus = profil::bukaDialog,
        saatTutupHapus = profil::tutupDialog,
        saatHapusAkun = profil::hapusAkun
    )
}
