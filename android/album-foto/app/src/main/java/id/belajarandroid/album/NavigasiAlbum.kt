package id.belajarandroid.album

import androidx.compose.runtime.Composable
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import kotlinx.serialization.Serializable

@Serializable
object Album

@Serializable
data class Lihat(val id: String)

@Composable
fun NavigasiAlbum(viewModel: AlbumViewModel = hiltViewModel()) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Album) {
        composable<Album> {
            LayarAlbum(
                viewModel = viewModel,
                saatBuka = { navController.navigate(Lihat(it.id)) { launchSingleTop = true } }
            )
        }
        composable<Lihat> { entri ->
            LayarLihat(
                idAwal = entri.toRoute<Lihat>().id,
                viewModel = viewModel,
                saatKembali = dropUnlessResumed { navController.popBackStack() },
                saatHapus = { foto ->
                    viewModel.hapus(foto)
                    navController.popBackStack()
                }
            )
        }
    }
}
