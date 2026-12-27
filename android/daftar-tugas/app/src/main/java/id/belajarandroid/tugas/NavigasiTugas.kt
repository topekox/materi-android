package id.belajarandroid.tugas

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import kotlinx.serialization.Serializable

@Serializable
object Daftar

/** id 0 berarti tugas baru. */
@Serializable
data class Sunting(val id: Long = 0)

@Composable
fun NavigasiTugas(
    /** Tugas dari notifikasi yang diketuk, atau null. */
    idDariNotifikasi: Long?,
    saatDibuka: () -> Unit,
    daftarViewModel: DaftarViewModel = hiltViewModel()
) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Daftar) {
        composable<Daftar> {
            LayarDaftar(
                viewModel = daftarViewModel,
                saatBuka = { navController.navigate(Sunting(it.id)) { launchSingleTop = true } },
                saatTambah = dropUnlessResumed { navController.navigate(Sunting()) }
            )
        }
        composable<Sunting> {
            LayarSunting(
                saatKembali = dropUnlessResumed { navController.popBackStack() },
                saatHapus = { tugas ->
                    daftarViewModel.hapus(tugas)
                    navController.popBackStack()
                }
            )
        }
    }

    if (idDariNotifikasi != null) {
        LaunchedEffect(idDariNotifikasi) {
            if (!navController.sedangMembuka(idDariNotifikasi)) {
                navController.navigate(Sunting(idDariNotifikasi))
            }
            saatDibuka()
        }
    }
}

private fun NavController.sedangMembuka(id: Long): Boolean {
    val entri = currentBackStackEntry ?: return false
    return entri.destination.hasRoute<Sunting>() && entri.toRoute<Sunting>().id == id
}
