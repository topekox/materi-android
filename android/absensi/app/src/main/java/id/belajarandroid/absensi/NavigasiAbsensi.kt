package id.belajarandroid.absensi

import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.serialization.Serializable

@Serializable
object RuteBeranda

@Serializable
object RuteRiwayat

@Serializable
data class RuteKamera(val idKaryawan: Long, val jenis: Jenis)

@Composable
fun NavigasiAbsensi() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = RuteBeranda) {
        composable<RuteBeranda> {
            LayarBeranda(
                saatAbsen = { karyawan, jenis ->
                    navController.navigate(RuteKamera(karyawan.id, jenis)) { launchSingleTop = true }
                },
                saatRiwayat = dropUnlessResumed { navController.navigate(RuteRiwayat) }
            )
        }
        composable<RuteKamera> {
            LayarKamera(saatKembali = dropUnlessResumed { navController.popBackStack() })
        }
        composable<RuteRiwayat> {
            LayarRiwayat(saatKembali = dropUnlessResumed { navController.popBackStack() })
        }
    }
}
