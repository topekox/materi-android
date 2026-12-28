package id.belajarandroid.restoran

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import id.belajarandroid.restoran.ui.theme.RestoranTheme

@Composable
fun LayarMenu(
    saatKeranjang: () -> Unit,
    saatRiwayat: () -> Unit,
    saatPetugas: () -> Unit,
    viewModel: MenuViewModel = hiltViewModel()
) {
    val menu by viewModel.menu.collectAsStateWithLifecycle()
    val keranjang by viewModel.keranjang.collectAsStateWithLifecycle()
    val terkunci by viewModel.terkunci.collectAsStateWithLifecycle()

    IsiLayarMenu(
        menu = menu,
        keranjang = keranjang,
        terkunci = terkunci,
        memuat = viewModel.memuat,
        masalah = viewModel.masalah,
        saatSegarkan = viewModel::segarkan,
        saatUbahJumlah = viewModel::ubahJumlah,
        saatKeranjang = saatKeranjang,
        saatRiwayat = saatRiwayat,
        saatPetugas = saatPetugas
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun IsiLayarMenu(
    menu: List<Menu>,
    keranjang: List<IsiKeranjang>,
    terkunci: Boolean,
    memuat: Boolean,
    masalah: String?,
    saatSegarkan: () -> Unit,
    saatUbahJumlah: (Menu, Int) -> Unit,
    saatKeranjang: () -> Unit,
    saatRiwayat: () -> Unit,
    saatPetugas: () -> Unit
) {
    var kategori by rememberSaveable { mutableStateOf<String?>(null) }
    var kata by rememberSaveable { mutableStateOf("") }
    val hasil = saring(menu, kategori, kata)
    val jumlah = keranjang.associate { it.menu.id to it.jumlah }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Restoran") },
                actions = {
                    TextButton(onClick = saatRiwayat) { Text(text = "Pesanan saya") }
                    TextButton(onClick = saatPetugas) { Text(text = "Petugas") }
                }
            )
        },
        bottomBar = { if (keranjang.isNotEmpty()) TombolKeranjang(keranjang, saatKeranjang) }
    ) { batas ->
        PullToRefreshBox(
            isRefreshing = memuat,
            onRefresh = saatSegarkan,
            modifier = Modifier
                .fillMaxSize()
                .padding(batas)
        ) {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 150.dp),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (masalah != null) Peringatan("$masalah Tarik ke bawah untuk mencoba lagi.")
                        if (terkunci) Peringatan("Pesananmu belum terkirim. Buka keranjang untuk mengirim ulang.")
                        OutlinedTextField(
                            value = kata,
                            onValueChange = { kata = it },
                            label = { Text(text = "Cari menu") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        PilihanKategori(menu.map { it.kategori }.distinct(), kategori) { kategori = it }
                    }
                }
                items(hasil, key = { it.id }) {
                    KartuMenu(it, jumlah[it.id] ?: 0, !terkunci) { selisih -> saatUbahJumlah(it, selisih) }
                }
                if (hasil.isEmpty() && menu.isNotEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Text(
                            text = "Tidak ada menu yang cocok.",
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(32.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PilihanKategori(semua: List<String>, dipilih: String?, saatPilih: (String?) -> Unit) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.horizontalScroll(rememberScrollState())
    ) {
        (listOf<String?>(null) + semua).forEach { kategori ->
            FilterChip(
                selected = kategori == dipilih,
                onClick = { saatPilih(kategori) },
                label = { Text(text = kategori ?: "Semua") }
            )
        }
    }
}

@Composable
private fun KartuMenu(menu: Menu, jumlah: Int, aktif: Boolean, saatUbah: (Int) -> Unit) {
    Card {
        AsyncImage(
            model = menu.alamatGambar(),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(4f / 3f)
                .alpha(if (menu.tersedia) 1f else 0.4f)
        )
        Column(modifier = Modifier.padding(12.dp)) {
            Text(text = menu.nama, style = MaterialTheme.typography.titleMedium)
            Text(
                text = menu.deskripsi,
                style = MaterialTheme.typography.bodySmall,
                minLines = 2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(text = rupiah(menu.harga), modifier = Modifier.padding(vertical = 8.dp))
            when {
                jumlah > 0 -> PengaturJumlah(menu, jumlah, aktif, saatUbah)
                else -> Button(
                    onClick = { saatUbah(1) },
                    enabled = aktif && menu.tersedia,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(text = if (menu.tersedia) "Tambah" else "Habis")
                }
            }
        }
    }
}

@Composable
private fun TombolKeranjang(keranjang: List<IsiKeranjang>, saatKlik: () -> Unit) {
    Box(
        modifier = Modifier
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal))
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Button(onClick = saatKlik, modifier = Modifier.fillMaxWidth()) {
            val jumlah = keranjang.sumOf { it.jumlah }
            val total = keranjang.sumOf { it.subtotal }
            Text(text = "Lihat keranjang: $jumlah item, ${rupiah(total)}")
        }
    }
}

val contohMenu = listOf(
    Menu(1, "Nasi Goreng", "Nasi goreng kampung dengan telur mata sapi", "Makanan", 25_000, "/a", true),
    Menu(2, "Mi Goreng", "Mi goreng dengan sawi dan bakso", "Makanan", 23_000, "/b", true),
    Menu(5, "Es Teh", "Teh manis dingin", "Minuman", 6_000, "/c", false),
    Menu(8, "Pisang Goreng", "Tiga potong pisang goreng renyah", "Camilan", 14_000, "/d", true)
)

@Preview(widthDp = 360, heightDp = 780)
@Composable
private fun LayarMenuPreview() {
    RestoranTheme(dynamicColor = false) {
        PratinjauGambar {
            IsiLayarMenu(
                menu = contohMenu,
                keranjang = listOf(IsiKeranjang(contohMenu[0], 2, "")),
                terkunci = false,
                memuat = false,
                masalah = null,
                saatSegarkan = {},
                saatUbahJumlah = { _, _ -> },
                saatKeranjang = {},
                saatRiwayat = {},
                saatPetugas = {}
            )
        }
    }
}
