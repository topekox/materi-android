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
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import id.belajarandroid.dompet.ui.theme.DompetHarianTheme

@Composable
fun LayarDompet(viewModel: DompetViewModel = viewModel(factory = DompetViewModel.Factory)) {
    val daftar by viewModel.daftar.collectAsStateWithLifecycle()
    val kategori by viewModel.kategori.collectAsStateWithLifecycle()
    val kategoriTerpilih by viewModel.kategoriTerpilih.collectAsStateWithLifecycle()
    var tambahTerbuka by rememberSaveable { mutableStateOf(false) }
    var idDiubah by rememberSaveable { mutableStateOf<Int?>(null) }

    IsiDompet(
        daftar = daftar,
        kategori = kategori,
        kategoriTerpilih = kategoriTerpilih,
        kata = viewModel.kata,
        saatCari = viewModel::ubahKata,
        saatKategori = viewModel::pilihKategori,
        saatTambah = { tambahTerbuka = true },
        saatUbah = { idDiubah = it.id },
        saatHapus = viewModel::hapus
    )

    val diubah = daftar?.find { it.pengeluaran.id == idDiubah }?.pengeluaran
    if (kategori.isNotEmpty() && (tambahTerbuka || diubah != null)) {
        val tutup = {
            tambahTerbuka = false
            idDiubah = null
        }
        DialogPengeluaran(
            awal = diubah,
            daftarKategori = kategori,
            saatSimpan = { nama, jumlah, catatan, kategoriId ->
                if (diubah == null) {
                    viewModel.tambah(nama, jumlah, catatan, kategoriId)
                } else {
                    viewModel.ubah(
                        diubah.copy(
                            nama = nama,
                            jumlah = jumlah,
                            catatan = catatan,
                            kategoriId = kategoriId
                        )
                    )
                }
                tutup()
            },
            saatTutup = tutup
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IsiDompet(
    daftar: List<PengeluaranLengkap>?,
    kategori: List<KategoriDenganTotal>,
    kategoriTerpilih: Int?,
    kata: String,
    saatCari: (String) -> Unit,
    saatKategori: (Int?) -> Unit,
    saatTambah: () -> Unit,
    saatUbah: (Pengeluaran) -> Unit,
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(bottom = 88.dp)
        ) {
            item { KartuTotal(daftar.orEmpty().sumOf { it.pengeluaran.jumlah }) }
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
            item { PilihanKategori(kategori, kategoriTerpilih, saatKategori) }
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
            Text(text = "Total yang tampil")
            Text(text = rupiah(total), style = MaterialTheme.typography.headlineMedium)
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
private fun ContohLayar(daftar: List<PengeluaranLengkap>, terpilih: Int?, kata: String) {
    DompetHarianTheme(dynamicColor = false) {
        IsiDompet(
            daftar = daftar,
            kategori = contohKategori,
            kategoriTerpilih = terpilih,
            kata = kata,
            saatCari = {},
            saatKategori = {},
            saatTambah = {},
            saatUbah = {},
            saatHapus = {}
        )
    }
}

@Preview(name = "Semua", widthDp = 360, heightDp = 800)
@Composable
private fun SemuaPreview() {
    ContohLayar(daftar = contohDaftar, terpilih = null, kata = "")
}

@Preview(name = "Disaring", widthDp = 360, heightDp = 800)
@Composable
private fun DisaringPreview() {
    ContohLayar(daftar = contohDaftar.filter { it.kategori == makanan }, terpilih = 1, kata = "")
}
