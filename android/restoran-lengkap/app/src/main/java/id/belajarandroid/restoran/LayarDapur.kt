package id.belajarandroid.restoran

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.belajarandroid.restoran.ui.theme.RestoranTheme

@Composable
fun LayarDapur(
    saatKembali: () -> Unit,
    viewModel: DapurViewModel = hiltViewModel(),
    masuk: MasukViewModel = hiltViewModel()
) {
    val menu by viewModel.menu.collectAsStateWithLifecycle()

    LayarTetapMenyala()
    SelamaTerlihat { viewModel.pantau() }
    IsiLayarDapur(
        antrean = viewModel.antrean,
        menu = menu,
        aktif = !viewModel.sibuk,
        peringatan = listOfNotNull(
            "$TIDAK_TERHUBUNG Antrean di bawah mungkin sudah berubah.".takeIf { !viewModel.terhubung },
            viewModel.masalah.takeIf { viewModel.terhubung }
        ),
        saatMulai = viewModel::mulaiMasak,
        saatSelesai = viewModel::selesaiMasak,
        saatUbahMenu = viewModel::ubahMenu,
        saatKembali = saatKembali,
        saatKeluar = masuk::keluar
    )
}

@Composable
private fun IsiLayarDapur(
    antrean: List<Pesanan>?,
    menu: List<Menu>,
    aktif: Boolean,
    peringatan: List<String>,
    saatMulai: (Pesanan) -> Unit,
    saatSelesai: (Pesanan) -> Unit,
    saatUbahMenu: (Menu, Boolean) -> Unit,
    saatKembali: () -> Unit,
    saatKeluar: () -> Unit
) {
    var tab by rememberSaveable { mutableIntStateOf(0) }

    KerangkaPetugas(
        judul = "Dapur",
        tab = listOf("Antrean (${antrean?.size ?: 0})", "Menu"),
        dipilih = tab,
        peringatan = peringatan,
        saatPilih = { tab = it },
        saatKembali = saatKembali,
        saatKeluar = saatKeluar
    ) {
        if (tab == 0) {
            if (antrean != null) isiAntrean(antrean, aktif, saatMulai, saatSelesai)
        } else {
            items(menu, key = { it.id }) { SakelarMenu(it, aktif) { ada -> saatUbahMenu(it, ada) } }
        }
    }
}

private fun LazyGridScope.isiAntrean(
    antrean: List<Pesanan>,
    aktif: Boolean,
    saatMulai: (Pesanan) -> Unit,
    saatSelesai: (Pesanan) -> Unit
) {
    val (dimasak, baru) = antrean.partition { it.status == Status.DIMASAK }

    if (antrean.isEmpty()) selebarLayar { Text(text = "Tidak ada pesanan. Pesanan baru muncul sendiri.") }
    if (dimasak.isNotEmpty()) judulBagian("Sedang dimasak")
    items(dimasak, key = { it.id }) { KartuPesanan(it, "Siap diantar", aktif) { saatSelesai(it) } }
    if (baru.isNotEmpty()) judulBagian("Menunggu")
    items(baru, key = { it.id }) { KartuPesanan(it, "Mulai masak", aktif) { saatMulai(it) } }
}

@Composable
private fun SakelarMenu(menu: Menu, aktif: Boolean, saatUbah: (Boolean) -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(
                value = menu.tersedia,
                enabled = aktif,
                role = Role.Switch,
                onValueChange = saatUbah
            )
            .padding(vertical = 8.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = menu.nama, style = MaterialTheme.typography.titleMedium)
            Text(text = if (menu.tersedia) "Tersedia" else "Habis")
        }
        Switch(checked = menu.tersedia, onCheckedChange = null, enabled = aktif)
    }
}

@Preview(widthDp = 360, heightDp = 780)
@Composable
private fun LayarDapurPreview() {
    RestoranTheme(dynamicColor = false) {
        IsiLayarDapur(
            antrean = listOf(
                contohPesanan,
                contohPesanan.copy(id = "lain", nomor = 8, meja = 2, status = Status.BARU)
            ),
            menu = contohMenu,
            aktif = true,
            peringatan = emptyList(),
            saatMulai = {},
            saatSelesai = {},
            saatUbahMenu = { _, _ -> },
            saatKembali = {},
            saatKeluar = {}
        )
    }
}
