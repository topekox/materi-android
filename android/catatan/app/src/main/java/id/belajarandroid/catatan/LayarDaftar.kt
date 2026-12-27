package id.belajarandroid.catatan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.belajarandroid.catatan.ui.theme.CatatanTheme

@Composable
fun LayarDaftar(
    viewModel: DaftarViewModel,
    saatBuka: (Catatan) -> Unit,
    saatTambah: () -> Unit
) {
    val keadaan by viewModel.keadaan.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }

    IsiDaftar(
        keadaan = keadaan,
        kata = viewModel.kata,
        snackbar = snackbar,
        saatCari = viewModel::ubahKata,
        saatUrutan = viewModel::ubahUrutan,
        saatSematkan = viewModel::ubahSematan,
        saatBuka = saatBuka,
        saatTambah = saatTambah
    )

    keadaan.terhapus?.let { terhapus ->
        LaunchedEffect(terhapus) {
            val hasil = snackbar.showSnackbar(
                message = "Catatan dihapus",
                actionLabel = "Urungkan",
                duration = SnackbarDuration.Long
            )
            if (hasil == SnackbarResult.ActionPerformed) {
                viewModel.urungkanHapus()
            } else {
                viewModel.pesanSelesai()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IsiDaftar(
    keadaan: KeadaanDaftar,
    kata: String,
    snackbar: SnackbarHostState,
    saatCari: (String) -> Unit,
    saatUrutan: (Urutan) -> Unit,
    saatSematkan: (Catatan) -> Unit,
    saatBuka: (Catatan) -> Unit,
    saatTambah: () -> Unit
) {
    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = { Text(text = "Catatan") },
                actions = { MenuUrutan(terpilih = keadaan.urutan, saatDipilih = saatUrutan) }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbar) },
        floatingActionButton = {
            FloatingActionButton(onClick = saatTambah) {
                Icon(
                    painter = painterResource(R.drawable.ic_tambah),
                    contentDescription = "Tambah catatan"
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                OutlinedTextField(
                    value = kata,
                    onValueChange = saatCari,
                    label = { Text(text = "Cari catatan") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            items(items = keadaan.daftar.orEmpty(), key = { it.id }) { catatan ->
                KartuCatatan(
                    catatan = catatan,
                    saatBuka = { saatBuka(catatan) },
                    saatSematkan = { saatSematkan(catatan) },
                    modifier = Modifier.animateItem()
                )
            }
            if (keadaan.daftar?.isEmpty() == true) {
                item {
                    Text(
                        text = if (kata.isBlank()) {
                            "Belum ada catatan. Ketuk + untuk menulis."
                        } else {
                            "Tidak ada catatan yang cocok"
                        },
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun MenuUrutan(terpilih: Urutan, saatDipilih: (Urutan) -> Unit) {
    var terbuka by remember { mutableStateOf(false) }

    Box {
        IconButton(onClick = { terbuka = true }) {
            Icon(
                painter = painterResource(R.drawable.ic_urut),
                contentDescription = "Urutkan"
            )
        }
        DropdownMenu(expanded = terbuka, onDismissRequest = { terbuka = false }) {
            for (urutan in Urutan.entries) {
                DropdownMenuItem(
                    text = { Text(text = urutan.nama) },
                    leadingIcon = { RadioButton(selected = urutan == terpilih, onClick = null) },
                    onClick = {
                        saatDipilih(urutan)
                        terbuka = false
                    }
                )
            }
        }
    }
}

@Composable
private fun KartuCatatan(
    catatan: Catatan,
    saatBuka: () -> Unit,
    saatSematkan: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(onClick = saatBuka, modifier = modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(start = 16.dp, top = 4.dp, bottom = 12.dp)) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = catatan.judul.ifBlank { "Tanpa judul" },
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (catatan.isi.isNotBlank()) {
                    Text(
                        text = catatan.isi,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = tanggal(catatan.diubah),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = saatSematkan) {
                Icon(
                    painter = painterResource(
                        if (catatan.disematkan) R.drawable.ic_pin else R.drawable.ic_pin_garis
                    ),
                    contentDescription = if (catatan.disematkan) {
                        "Lepas sematan ${catatan.judul}"
                    } else {
                        "Sematkan ${catatan.judul}"
                    }
                )
            }
        }
    }
}

val contohCatatan = listOf(
    Catatan("1", "Belanja", "Beras 5 kg, telur, sabun cuci", 1_798_340_400_000, disematkan = true),
    Catatan("2", "Ide liburan", "Naik kereta ke Yogyakarta, lalu ke pantai", 1_798_336_800_000),
    Catatan("3", "", "Nomor antrean servis motor: 27", 1_798_333_200_000)
)

@Composable
private fun ContohLayar(keadaan: KeadaanDaftar) {
    CatatanTheme(dynamicColor = false) {
        IsiDaftar(
            keadaan = keadaan,
            kata = "",
            snackbar = remember { SnackbarHostState() },
            saatCari = {},
            saatUrutan = {},
            saatSematkan = {},
            saatBuka = {},
            saatTambah = {}
        )
    }
}

@Preview(name = "Berisi", widthDp = 360, heightDp = 800)
@Composable
private fun BerisiPreview() {
    ContohLayar(KeadaanDaftar(daftar = contohCatatan))
}

@Preview(name = "Kosong", widthDp = 360, heightDp = 800)
@Composable
private fun KosongPreview() {
    ContohLayar(KeadaanDaftar(daftar = emptyList()))
}
