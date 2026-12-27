package id.belajarandroid.dompet

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import id.belajarandroid.dompet.ui.theme.DompetHarianTheme

@Composable
fun LayarDompet(viewModel: DompetViewModel = viewModel(factory = DompetViewModel.Factory)) {
    val daftar by viewModel.daftar.collectAsStateWithLifecycle()
    val total by viewModel.total.collectAsStateWithLifecycle()
    var dialogTerbuka by rememberSaveable { mutableStateOf(false) }

    IsiDompet(
        daftar = daftar,
        total = total,
        saatTambah = { dialogTerbuka = true },
        saatHapus = viewModel::hapus
    )

    if (dialogTerbuka) {
        DialogTambah(
            saatSimpan = { nama, jumlah, kategori ->
                viewModel.tambah(nama, jumlah, kategori)
                dialogTerbuka = false
            },
            saatTutup = { dialogTerbuka = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IsiDompet(
    daftar: List<Pengeluaran>?,
    total: Long,
    saatTambah: () -> Unit,
    saatHapus: (Pengeluaran) -> Unit
) {
    Scaffold(
        topBar = { TopAppBar(title = { Text(text = "Dompet Harian") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = saatTambah) {
                Icon(
                    painter = painterResource(R.drawable.ic_tambah),
                    contentDescription = "Tambah pengeluaran"
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            KartuTotal(total)
            when {
                daftar == null -> Unit
                daftar.isEmpty() -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "Belum ada pengeluaran")
                }
                else -> LazyColumn(contentPadding = PaddingValues(bottom = 88.dp)) {
                    items(items = daftar, key = { it.id }) { pengeluaran ->
                        BarisPengeluaran(
                            pengeluaran = pengeluaran,
                            saatHapus = { saatHapus(pengeluaran) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KartuTotal(total: Long) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(text = "Total pengeluaran")
            Text(text = rupiah(total), style = MaterialTheme.typography.headlineMedium)
        }
    }
}

@Composable
private fun BarisPengeluaran(pengeluaran: Pengeluaran, saatHapus: () -> Unit) {
    ListItem(
        headlineContent = { Text(text = pengeluaran.nama) },
        supportingContent = {
            Text(text = "${pengeluaran.kategori} • ${tulisWaktu(pengeluaran.waktu)}")
        },
        trailingContent = {
            Text(
                text = rupiah(pengeluaran.jumlah),
                style = MaterialTheme.typography.titleMedium
            )
        },
        leadingContent = {
            IconButton(onClick = saatHapus) {
                Icon(
                    painter = painterResource(R.drawable.ic_sampah),
                    contentDescription = "Hapus ${pengeluaran.nama}"
                )
            }
        }
    )
}

private val contohPengeluaran = listOf(
    Pengeluaran(3, "Bensin", 30_000, "Transportasi", 1_798_340_400_000),
    Pengeluaran(2, "Nasi goreng", 18_000, "Makanan", 1_798_336_800_000),
    Pengeluaran(1, "Kopi susu", 15_000, "Makanan", 1_798_333_200_000)
)

@Preview(name = "Ada isi", widthDp = 360, heightDp = 480)
@Composable
private fun AdaIsiPreview() {
    DompetHarianTheme(dynamicColor = false) {
        IsiDompet(contohPengeluaran, total = 63_000, saatTambah = {}, saatHapus = {})
    }
}

@Preview(name = "Kosong", widthDp = 360, heightDp = 480)
@Composable
private fun KosongPreview() {
    DompetHarianTheme(dynamicColor = false) {
        IsiDompet(emptyList(), total = 0, saatTambah = {}, saatHapus = {})
    }
}
