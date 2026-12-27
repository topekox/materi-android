package id.belajarandroid.dompet

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import id.belajarandroid.dompet.ui.theme.DompetHarianTheme

@Composable
fun LayarDompet(viewModel: DompetViewModel = viewModel(factory = DompetViewModel.Factory)) {
    val keadaan by viewModel.keadaan.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    var tambahTerbuka by rememberSaveable { mutableStateOf(false) }
    var anggaranTerbuka by rememberSaveable { mutableStateOf(false) }
    var idDiubah by rememberSaveable { mutableStateOf<Int?>(null) }

    IsiDompet(
        keadaan = keadaan,
        kata = viewModel.kata,
        snackbar = snackbar,
        saatCari = viewModel::ubahKata,
        saatKategori = viewModel::pilihKategori,
        saatAnggaran = { anggaranTerbuka = true },
        saatTambah = { tambahTerbuka = true },
        saatUbah = { idDiubah = it.id },
        saatHapus = viewModel::hapus
    )

    keadaan.terhapus?.let { terhapus ->
        LaunchedEffect(terhapus) {
            val hasil = snackbar.showSnackbar(
                message = "${terhapus.nama} dihapus",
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

    val diubah = keadaan.daftar?.find { it.pengeluaran.id == idDiubah }?.pengeluaran
    if (keadaan.kategori.isNotEmpty() && (tambahTerbuka || diubah != null)) {
        val tutup = {
            tambahTerbuka = false
            idDiubah = null
        }
        DialogPengeluaran(
            awal = diubah,
            daftarKategori = keadaan.kategori,
            saatSimpan = {
                viewModel.simpan(it)
                tutup()
            },
            saatTutup = tutup
        )
    }

    if (anggaranTerbuka) {
        DialogAnggaran(
            awal = keadaan.ringkasan.anggaran,
            saatSimpan = {
                viewModel.ubahAnggaran(it)
                anggaranTerbuka = false
            },
            saatTutup = { anggaranTerbuka = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IsiDompet(
    keadaan: KeadaanDompet,
    kata: String,
    snackbar: SnackbarHostState,
    saatCari: (String) -> Unit,
    saatKategori: (Int?) -> Unit,
    saatAnggaran: () -> Unit,
    saatTambah: () -> Unit,
    saatUbah: (Pengeluaran) -> Unit,
    saatHapus: (Pengeluaran) -> Unit
) {
    val daftar = keadaan.daftar

    Scaffold(
        topBar = { TopAppBar(title = { Text(text = "Dompet Harian") }) },
        snackbarHost = { SnackbarHost(hostState = snackbar) },
        floatingActionButton = {
            FloatingActionButton(onClick = saatTambah) {
                Icon(
                    painter = painterResource(R.drawable.ic_tambah),
                    contentDescription = "Tambah pengeluaran"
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
            item { KartuAnggaran(keadaan.ringkasan, saatAnggaran) }
            item {
                OutlinedTextField(
                    value = kata,
                    onValueChange = saatCari,
                    label = { Text(text = "Cari nama") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                )
            }
            item { PilihanKategori(keadaan.kategori, keadaan.kategoriTerpilih, saatKategori) }
            items(items = daftar.orEmpty(), key = { it.pengeluaran.id }) { lengkap ->
                BarisPengeluaran(
                    lengkap = lengkap,
                    saatUbah = { saatUbah(lengkap.pengeluaran) },
                    saatHapus = { saatHapus(lengkap.pengeluaran) }
                )
            }
            if (daftar != null && daftar.isEmpty()) {
                item {
                    Text(
                        text = "Tidak ada pengeluaran",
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
private fun PilihanKategori(
    kategori: List<KategoriDenganTotal>,
    terpilih: Int?,
    saatDipilih: (Int?) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            FilterChip(
                selected = terpilih == null,
                onClick = { saatDipilih(null) },
                label = { Text(text = "Semua") }
            )
        }
        items(items = kategori, key = { it.id }) { pilihan ->
            FilterChip(
                selected = pilihan.id == terpilih,
                onClick = { saatDipilih(pilihan.id) },
                label = { Text(text = "${pilihan.nama} ${rupiah(pilihan.total)}") }
            )
        }
    }
}

@Composable
private fun KartuAnggaran(ringkasan: Ringkasan, saatDiketuk: () -> Unit) {
    Card(
        onClick = saatDiketuk,
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(text = "Terpakai bulan ini")
            Text(
                text = rupiah(ringkasan.terpakai),
                style = MaterialTheme.typography.headlineMedium
            )
            when {
                ringkasan.anggaran == 0L -> Text(text = "Ketuk untuk mengatur anggaran")
                ringkasan.sisa < 0 -> Text(
                    text = "Lewat ${rupiah(-ringkasan.sisa)} dari ${rupiah(ringkasan.anggaran)}",
                    fontWeight = FontWeight.Bold
                )
                else -> Text(
                    text = "Sisa ${rupiah(ringkasan.sisa)} dari ${rupiah(ringkasan.anggaran)}"
                )
            }
        }
    }
}

@Composable
private fun BarisPengeluaran(
    lengkap: PengeluaranLengkap,
    saatUbah: () -> Unit,
    saatHapus: () -> Unit
) {
    val pengeluaran = lengkap.pengeluaran
    ListItem(
        modifier = Modifier.clickable(onClickLabel = "Ubah", onClick = saatUbah),
        headlineContent = { Text(text = pengeluaran.nama) },
        supportingContent = {
            Column {
                Text(text = "${lengkap.kategori.nama} • ${tulisWaktu(pengeluaran.waktu)}")
                if (pengeluaran.catatan.isNotEmpty()) Text(text = pengeluaran.catatan)
            }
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

private val makanan = Kategori(1, "Makanan")
private val transportasi = Kategori(2, "Transportasi")

private val contohKategori = listOf(
    KategoriDenganTotal(1, "Makanan", 33_000),
    KategoriDenganTotal(2, "Transportasi", 30_000)
)

private val contohDaftar = listOf(
    PengeluaranLengkap(
        Pengeluaran(3, "Bensin", 30_000, 1_798_340_400_000, "Isi penuh", kategoriId = 2),
        transportasi
    ),
    PengeluaranLengkap(
        Pengeluaran(2, "Nasi goreng", 18_000, 1_798_336_800_000, kategoriId = 1),
        makanan
    ),
    PengeluaranLengkap(
        Pengeluaran(1, "Kopi susu", 15_000, 1_798_333_200_000, kategoriId = 1),
        makanan
    )
)

@Composable
private fun ContohLayar(keadaan: KeadaanDompet) {
    DompetHarianTheme(dynamicColor = false) {
        IsiDompet(
            keadaan = keadaan,
            kata = "",
            snackbar = remember { SnackbarHostState() },
            saatCari = {},
            saatKategori = {},
            saatAnggaran = {},
            saatTambah = {},
            saatUbah = {},
            saatHapus = {}
        )
    }
}

@Preview(name = "Ada sisa", widthDp = 360, heightDp = 800)
@Composable
private fun AdaSisaPreview() {
    ContohLayar(KeadaanDompet(contohDaftar, contohKategori, null, Ringkasan(63_000, 500_000)))
}

@Preview(name = "Lewat anggaran", widthDp = 360, heightDp = 800)
@Composable
private fun LewatAnggaranPreview() {
    ContohLayar(KeadaanDompet(contohDaftar, contohKategori, null, Ringkasan(63_000, 50_000)))
}
