package id.belajarandroid.resep

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import id.belajarandroid.resep.ui.theme.ResepDapurTheme

enum class Tab(val rute: Any, val nama: String, @param:DrawableRes val ikon: Int) {
    BERANDA(Beranda, "Resep", R.drawable.ic_resep),
    FAVORIT(Favorit, "Favorit", R.drawable.ic_favorit)
}

private fun NavDestination?.adalah(tab: Tab): Boolean =
    this?.hasRoute(tab.rute::class) == true

@Composable
fun AplikasiResep(viewModel: ResepViewModel = viewModel()) {
    val favorit by viewModel.favorit.collectAsStateWithLifecycle()
    KerangkaAplikasi(favorit = favorit, saatFavorit = viewModel::ubahFavorit)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KerangkaAplikasi(favorit: Set<Int>, saatFavorit: (Int) -> Unit) {
    val navController = rememberNavController()
    val entri by navController.currentBackStackEntryAsState()
    val tujuan = entri?.destination
    val tabAktif = Tab.entries.find { tujuan.adalah(it) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = when {
                            tabAktif != null -> tabAktif.nama
                            tujuan?.hasRoute<Masak>() == true -> "Memasak"
                            else -> "Detail resep"
                        }
                    )
                },
                navigationIcon = {
                    if (tujuan != null && tabAktif == null) {
                        IconButton(
                            onClick = {
                                // Abaikan ketukan saat perpindahan layar belum selesai.
                                if (entri?.lifecycle?.currentState == Lifecycle.State.RESUMED) {
                                    navController.popBackStack()
                                }
                            }
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_kembali),
                                contentDescription = "Kembali"
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            if (tabAktif != null) {
                BarisTab(tabAktif = tabAktif, saatDipilih = { navController.pindahTab(it) })
            }
        }
    ) { innerPadding ->
        IsiNavigasi(
            navController = navController,
            favorit = favorit,
            saatFavorit = saatFavorit,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

@Composable
fun IsiNavigasi(
    navController: NavHostController,
    favorit: Set<Int>,
    saatFavorit: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    NavHost(navController = navController, startDestination = Beranda, modifier = modifier) {
        composable<Beranda> {
            DaftarResep(
                daftar = semuaResep,
                saatDipilih = { id ->
                    navController.navigate(Detail(id)) { launchSingleTop = true }
                }
            )
        }
        composable<Favorit> {
            DaftarResep(
                daftar = semuaResep.filter { it.id in favorit },
                saatDipilih = { id ->
                    navController.navigate(Detail(id)) { launchSingleTop = true }
                }
            )
        }
        composable<Detail> { entri ->
            val rute = entri.toRoute<Detail>()
            LayarDetail(
                resep = cariResep(rute.resepId),
                favorit = rute.resepId in favorit,
                saatFavorit = { saatFavorit(rute.resepId) },
                saatMasak = {
                    navController.navigate(Masak(rute.resepId)) { launchSingleTop = true }
                }
            )
        }
        composable<Masak> { entri ->
            LayarMasak(
                resep = cariResep(entri.toRoute<Masak>().resepId),
                saatSelesai = dropUnlessResumed {
                    navController.popBackStack(route = Beranda, inclusive = false)
                }
            )
        }
    }
}

@Composable
private fun BarisTab(tabAktif: Tab, saatDipilih: (Tab) -> Unit) {
    NavigationBar {
        for (tab in Tab.entries) {
            NavigationBarItem(
                selected = tab == tabAktif,
                onClick = { saatDipilih(tab) },
                icon = { Icon(painter = painterResource(tab.ikon), contentDescription = null) },
                label = { Text(text = tab.nama) }
            )
        }
    }
}

private fun NavHostController.pindahTab(tab: Tab) {
    navigate(tab.rute) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

@Preview(name = "Aplikasi", heightDp = 640)
@Composable
private fun AplikasiResepPreview() {
    ResepDapurTheme {
        KerangkaAplikasi(favorit = setOf(3), saatFavorit = {})
    }
}
