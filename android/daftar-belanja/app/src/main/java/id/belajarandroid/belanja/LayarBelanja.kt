package id.belajarandroid.belanja

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import id.belajarandroid.belanja.ui.theme.DaftarBelanjaTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LayarBelanja(viewModel: BelanjaViewModel = viewModel()) {
    val daftar by viewModel.daftar.collectAsStateWithLifecycle()
    var tambahTerbuka by rememberSaveable { mutableStateOf(false) }
    var konfirmasiTerbuka by rememberSaveable { mutableStateOf(false) }

    val snackbar = remember { SnackbarHostState() }
    val lingkup = rememberCoroutineScope()
    val perilakuGulir = TopAppBarDefaults.pinnedScrollBehavior()

    Scaffold(
        modifier = Modifier.nestedScroll(perilakuGulir.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text(text = "Daftar Belanja") },
                actions = {
                    MenuLainnya(
                        aktif = daftar.isNotEmpty(),
                        saatTandaiSemua = viewModel::tandaiSemua,
                        saatHapusSemua = { konfirmasiTerbuka = true }
                    )
                },
                scrollBehavior = perilakuGulir
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { tambahTerbuka = true }) {
                Icon(
                    painter = painterResource(R.drawable.ic_tambah),
                    contentDescription = "Tambah barang"
                )
            }
        },
        snackbarHost = { SnackbarHost(hostState = snackbar) }
    ) { innerPadding ->
        IsiBelanja(
            daftar = daftar,
            saatDicentang = viewModel::ubahStatus,
            saatDihapus = { barang ->
                val posisi = viewModel.hapus(barang)
                lingkup.launch {
                    snackbar.currentSnackbarData?.dismiss()
                    val hasil = snackbar.showSnackbar(
                        message = "${barang.nama} dihapus",
                        actionLabel = "Urungkan",
                        duration = SnackbarDuration.Long
                    )
                    if (hasil == SnackbarResult.ActionPerformed) {
                        viewModel.kembalikan(barang, posisi)
                    }
                }
            },
            modifier = Modifier.padding(innerPadding)
        )
    }

    if (tambahTerbuka) {
        DialogTambah(
            saatTutup = { tambahTerbuka = false },
            saatSimpan = { nama ->
                viewModel.tambah(nama)
                tambahTerbuka = false
            }
        )
    }

    if (konfirmasiTerbuka) {
        DialogHapusSemua(
            jumlah = daftar.size,
            saatTutup = { konfirmasiTerbuka = false },
            saatHapus = {
                viewModel.hapusSemua()
                konfirmasiTerbuka = false
            }
        )
    }
}

@Composable
fun MenuLainnya(aktif: Boolean, saatTandaiSemua: () -> Unit, saatHapusSemua: () -> Unit) {
    var terbuka by remember { mutableStateOf(false) }

    Box {
        IconButton(onClick = { terbuka = true }) {
            Icon(
                painter = painterResource(R.drawable.ic_menu),
                contentDescription = "Menu lainnya"
            )
        }
        DropdownMenu(expanded = terbuka, onDismissRequest = { terbuka = false }) {
            DropdownMenuItem(
                text = { Text(text = "Tandai semua dibeli") },
                onClick = {
                    terbuka = false
                    saatTandaiSemua()
                },
                enabled = aktif
            )
            DropdownMenuItem(
                text = { Text(text = "Hapus semua") },
                onClick = {
                    terbuka = false
                    saatHapusSemua()
                },
                enabled = aktif
            )
        }
    }
}

@Composable
fun IsiBelanja(
    daftar: List<Barang>,
    saatDicentang: (Barang) -> Unit,
    saatDihapus: (Barang) -> Unit,
    modifier: Modifier = Modifier
) {
    if (daftar.isEmpty()) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(text = "Belum ada barang. Tekan + untuk menambah.")
        }
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 88.dp)
    ) {
        Text(
            text = "${daftar.count { it.sudahDibeli }} dari ${daftar.size} sudah dibeli",
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            style = MaterialTheme.typography.titleSmall
        )
        for (barang in daftar) {
            BarisBarang(
                barang = barang,
                saatDicentang = { saatDicentang(barang) },
                saatDihapus = { saatDihapus(barang) }
            )
        }
    }
}

@Composable
fun BarisBarang(barang: Barang, saatDicentang: () -> Unit, saatDihapus: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(
                value = barang.sudahDibeli,
                role = Role.Checkbox,
                onValueChange = { saatDicentang() }
            )
            .heightIn(min = 56.dp)
            .padding(start = 16.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(checked = barang.sudahDibeli, onCheckedChange = null)
        Text(
            text = barang.nama,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp),
            textDecoration = if (barang.sudahDibeli) TextDecoration.LineThrough else null
        )
        IconButton(onClick = saatDihapus) {
            Icon(
                painter = painterResource(R.drawable.ic_sampah),
                contentDescription = "Hapus ${barang.nama}"
            )
        }
    }
}

@Preview(name = "Layar", heightDp = 600)
@Composable
private fun LayarBelanjaPreview() {
    DaftarBelanjaTheme {
        LayarBelanja(viewModel = remember { BelanjaViewModel() })
    }
}
