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

@Serializable
object RuteAbsenWajah

@Serializable
data class RuteDaftarWajah(val idKaryawan: Long)

@Composable
fun NavigasiAbsensi() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = RuteBeranda) {
        composable<RuteBeranda> {
            LayarBeranda(
                saatAbsen = { karyawan, jenis ->
                    navController.navigate(RuteKamera(karyawan.id, jenis)) { launchSingleTop = true }
                },
                saatAbsenWajah = dropUnlessResumed { navController.navigate(RuteAbsenWajah) },
                saatDaftarWajah = { karyawan ->
                    navController.navigate(RuteDaftarWajah(karyawan.id)) { launchSingleTop = true }
                },
                saatRiwayat = dropUnlessResumed { navController.navigate(RuteRiwayat) }
            )
        }
        composable<RuteKamera> {
            LayarKamera(saatKembali = dropUnlessResumed { navController.popBackStack() })
        }
        composable<RuteAbsenWajah> {
            LayarAbsenWajah(saatKembali = dropUnlessResumed { navController.popBackStack() })
        }
        composable<RuteDaftarWajah> {
            LayarDaftarWajah(saatKembali = dropUnlessResumed { navController.popBackStack() })
        }
        composable<RuteRiwayat> {
            LayarRiwayat(saatKembali = dropUnlessResumed { navController.popBackStack() })
        }
    }
}
