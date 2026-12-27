package id.belajarandroid.kuis

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.serialization.Serializable

@Serializable
data object RuteBeranda

@Serializable
data object RuteKuis

/** Layar yang tampil ditentukan oleh satu hal: sudah masuk atau belum. */
@Composable
fun AplikasiUtama(akun: AkunViewModel) {
    val pengguna by akun.pengguna.collectAsStateWithLifecycle()

    when (val aktif = pengguna) {
        null -> LayarAkun(
            keadaan = akun.keadaan,
            saatUbahIsian = akun::ubahIsian,
            saatKirim = akun::kirim,
            saatLupaSandi = akun::lupaSandi,
            saatGantiMode = akun::gantiMode
        )
        else -> NavigasiKuis(pengguna = aktif, saatKeluar = akun::keluar)
    }
}

@Composable
private fun NavigasiKuis(pengguna: Pengguna, saatKeluar: () -> Unit) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = RuteBeranda) {
        composable<RuteBeranda> {
            val peringkat: PeringkatViewModel = viewModel(factory = PeringkatViewModel.Factory)
            val keadaan by peringkat.keadaan.collectAsStateWithLifecycle()

            LayarBeranda(
                pengguna = pengguna,
                peringkat = keadaan,
                saatMulai = dropUnlessResumed { navController.navigate(RuteKuis) },
                saatCobaLagi = peringkat::cobaLagi,
                saatKeluar = saatKeluar
            )
        }
        composable<RuteKuis> {
            // Hidup selama layar kuis terbuka, jadi setiap ronde baru dimulai dari nol.
            val kuis: KuisViewModel = viewModel(factory = KuisViewModel.Factory)

            LayarKuis(
                keadaan = kuis.keadaan,
                sisaWaktu = { kuis.sisaWaktu },
                saatJawab = kuis::jawab,
                saatLanjut = kuis::lanjut,
                saatMulai = kuis::mulai,
                saatSimpanLagi = kuis::cobaSimpanLagi,
                saatKeluar = dropUnlessResumed { navController.popBackStack() }
            )
        }
    }
}
