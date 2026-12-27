package id.belajarandroid.catatan

import androidx.compose.runtime.Composable
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import java.util.UUID
import kotlinx.serialization.Serializable

@Serializable
object Daftar

@Serializable
data class Tulis(val id: String)

@Composable
fun NavigasiCatatan(daftarViewModel: DaftarViewModel = hiltViewModel()) {
    val navController = rememberNavController()

    fun buka(id: String) = navController.navigate(Tulis(id)) { launchSingleTop = true }

    NavHost(navController = navController, startDestination = Daftar) {
        composable<Daftar> {
            LayarDaftar(
                viewModel = daftarViewModel,
                saatBuka = { buka(it.id) },
                saatTambah = dropUnlessResumed { buka(UUID.randomUUID().toString()) }
            )
        }
        composable<Tulis> {
            LayarTulis(
                saatKembali = dropUnlessResumed { navController.popBackStack() },
                saatHapus = { catatan ->
                    if (!catatan.kosong) daftarViewModel.hapus(catatan)
                    navController.popBackStack()
                }
            )
        }
    }
}
