package id.belajarandroid.tugas

import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.belajarandroid.tugas.ui.theme.DaftarTugasTheme

@Composable
fun LayarDaftar(
    viewModel: DaftarViewModel,
    saatBuka: (Tugas) -> Unit,
    saatTambah: () -> Unit
) {
    val keadaan by viewModel.keadaan.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }

    IsiDaftar(
        keadaan = keadaan,
        snackbar = snackbar,
        saatSelesai = viewModel::ubahSelesai,
        saatBuka = saatBuka,
        saatTambah = saatTambah
    )

    keadaan.terhapus?.let { terhapus ->
        LaunchedEffect(terhapus) {
            val hasil = snackbar.showSnackbar(
                message = "Tugas dihapus",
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
    snackbar: SnackbarHostState,
    saatSelesai: (Tugas) -> Unit,
    saatBuka: (Tugas) -> Unit,
    saatTambah: () -> Unit
) {
    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = { TopAppBar(title = { Text(text = "Daftar Tugas") }) },
        snackbarHost = { SnackbarHost(hostState = snackbar) },
        floatingActionButton = {
            FloatingActionButton(onClick = saatTambah) {
                Icon(
                    painter = painterResource(R.drawable.ic_tambah),
                    contentDescription = "Tambah tugas"
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(bottom = 88.dp)
        ) {
            keadaan.kelompok?.forEach { (kelompok, daftar) ->
                item(key = kelompok.name) {
                    JudulKelompok(kelompok = kelompok, modifier = Modifier.animateItem())
                }
                items(items = daftar, key = { it.id }) { tugas ->
                    BarisTugas(
                        tugas = tugas,
                        terlambat = kelompok == Kelompok.TERLAMBAT,
                        sekarang = keadaan.sekarang,
                        saatSelesai = { saatSelesai(tugas) },
                        saatBuka = { saatBuka(tugas) },
                        modifier = Modifier.animateItem()
                    )
                }
            }
            if (keadaan.kelompok?.isEmpty() == true) {
                item {
                    Text(
                        text = "Belum ada tugas. Ketuk + untuk menambah.",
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
private fun JudulKelompok(kelompok: Kelompok, modifier: Modifier = Modifier) {
    Text(
        text = kelompok.nama,
        style = MaterialTheme.typography.titleSmall,
        color = if (kelompok == Kelompok.TERLAMBAT) {
            MaterialTheme.colorScheme.error
        } else {
            MaterialTheme.colorScheme.primary
        },
        modifier = modifier
            .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 4.dp)
            .semantics { heading() }
    )
}

@Composable
private fun BarisTugas(
    tugas: Tugas,
    terlambat: Boolean,
    sekarang: Long,
    saatSelesai: () -> Unit,
    saatBuka: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClickLabel = "Ubah tugas", onClick = saatBuka)
            .padding(horizontal = 4.dp, vertical = 4.dp)
    ) {
        Checkbox(
            checked = tugas.selesai,
            onCheckedChange = { saatSelesai() },
            modifier = Modifier.semantics { contentDescription = "Selesai: ${tugas.judul}" }
        )
        Column(modifier = Modifier.padding(end = 12.dp)) {
            Text(
                text = tugas.judul,
                style = MaterialTheme.typography.bodyLarge,
                textDecoration = if (tugas.selesai) TextDecoration.LineThrough else null,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (tugas.tenggat != null) {
                Text(
                    text = labelWaktu(tugas.tenggat, sekarang),
                    style = MaterialTheme.typography.bodySmall,
                    color = if (terlambat) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
        }
    }
}

private const val SEKARANG = 1_798_340_400_000
private const val SATU_JAM = 3_600_000L

private val contohTugas = listOf(
    Tugas(1, "Bayar listrik", tenggat = SEKARANG - SATU_JAM),
    Tugas(2, "Ambil paket di pos satpam", tenggat = SEKARANG + SATU_JAM),
    Tugas(3, "Servis motor", tenggat = SEKARANG + 26 * SATU_JAM),
    Tugas(4, "Rapikan rak buku"),
    Tugas(5, "Beli sabun cuci", selesai = true)
)

@Composable
private fun Contoh(daftar: List<Tugas>) {
    DaftarTugasTheme(dynamicColor = false) {
        IsiDaftar(
            keadaan = KeadaanDaftar(kelompokkan(daftar, SEKARANG), SEKARANG),
            snackbar = remember { SnackbarHostState() },
            saatSelesai = {},
            saatBuka = {},
            saatTambah = {}
        )
    }
}

@Preview(name = "Berisi", widthDp = 360, heightDp = 720)
@Composable
private fun BerisiPreview() = Contoh(contohTugas)

@Preview(name = "Kosong", widthDp = 360, heightDp = 720)
@Composable
private fun KosongPreview() = Contoh(emptyList())
