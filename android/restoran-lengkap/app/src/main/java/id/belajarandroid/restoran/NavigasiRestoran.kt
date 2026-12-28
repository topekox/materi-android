package id.belajarandroid.restoran

import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.serialization.Serializable

@Serializable
object RuteMenu

@Serializable
object RuteKeranjang

@Serializable
object RuteRiwayat

@Serializable
object RutePetugas

@Serializable
data class RutePesanan(val id: String)

@Composable
fun NavigasiRestoran() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = RuteMenu) {
        composable<RuteMenu> {
            LayarMenu(
                saatKeranjang = dropUnlessResumed { navController.navigate(RuteKeranjang) },
                saatRiwayat = dropUnlessResumed { navController.navigate(RuteRiwayat) },
                saatPetugas = dropUnlessResumed { navController.navigate(RutePetugas) }
            )
        }
        composable<RuteKeranjang> {
            LayarKeranjang(
                saatKembali = dropUnlessResumed { navController.popBackStack() },
                saatDipesan = { id ->
                    // Tombol kembali dari halaman status langsung menuju menu.
                    navController.navigate(RutePesanan(id)) { popUpTo<RuteMenu>() }
                }
            )
        }
        composable<RuteRiwayat> {
            LayarRiwayat(
                saatKembali = dropUnlessResumed { navController.popBackStack() },
                saatBuka = { navController.navigate(RutePesanan(it)) { launchSingleTop = true } }
            )
        }
        composable<RutePetugas> {
            LayarPetugas(saatKembali = dropUnlessResumed { navController.popBackStack() })
        }
        composable<RutePesanan> {
            LayarPesanan(saatKembali = dropUnlessResumed { navController.popBackStack() })
        }
    }
}
