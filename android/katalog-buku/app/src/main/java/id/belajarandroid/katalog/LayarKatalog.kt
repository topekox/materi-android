package id.belajarandroid.katalog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import id.belajarandroid.katalog.ui.theme.KatalogBukuTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LayarKatalog(modeGridAwal: Boolean = false, viewModel: KatalogViewModel = viewModel()) {
    val keadaan by viewModel.keadaan.collectAsStateWithLifecycle()
    var modeGrid by rememberSaveable { mutableStateOf(modeGridAwal) }

    // Kategori atau urutan berganti: mulai lagi dari atas.
    val posisi = key(keadaan.kategori, keadaan.urutanTerbalik) { rememberLazyListState() }
    val posisiGrid = key(keadaan.kategori, keadaan.urutanTerbalik) { rememberLazyGridState() }
    val lingkup = rememberCoroutineScope()
    val sudahJauh by remember(posisi, posisiGrid) {
        derivedStateOf {
            val pertama = if (modeGrid) posisiGrid.firstVisibleItemIndex else posisi.firstVisibleItemIndex
            pertama > 5
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Katalog Buku") },
                actions = {
                    IconButton(onClick = viewModel::balikUrutan) {
                        Icon(
                            painter = painterResource(R.drawable.ic_urut),
                            contentDescription = "Balik urutan"
                        )
                    }
                    IconButton(onClick = { modeGrid = !modeGrid }) {
                        Icon(
                            painter = painterResource(
                                if (modeGrid) R.drawable.ic_daftar else R.drawable.ic_grid
                            ),
                            contentDescription = if (modeGrid) "Tampilkan daftar" else "Tampilkan grid"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            if (sudahJauh) {
                SmallFloatingActionButton(
                    onClick = {
                        lingkup.launch {
                            if (modeGrid) {
                                posisiGrid.animateScrollToItem(0)
                            } else {
                                posisi.animateScrollToItem(0)
                            }
                        }
                    }
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_atas),
                        contentDescription = "Kembali ke atas"
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            BarisKategori(terpilih = keadaan.kategori, saatDipilih = viewModel::pilihKategori)
            if (modeGrid) {
                GridBuku(
                    keadaan = keadaan,
                    saatFavorit = viewModel::ubahFavorit,
                    posisi = posisiGrid
                )
            } else {
                DaftarBuku(
                    keadaan = keadaan,
                    saatFavorit = viewModel::ubahFavorit,
                    posisi = posisi
                )
            }
        }
    }
}

@Composable
fun BarisKategori(terpilih: Kategori?, saatDipilih: (Kategori?) -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            FilterChip(
                selected = terpilih == null,
                onClick = { saatDipilih(null) },
                label = { Text(text = "Semua") }
            )
        }
        items(items = Kategori.entries) { kategori ->
            FilterChip(
                selected = terpilih == kategori,
                onClick = { saatDipilih(kategori) },
                label = { Text(text = kategori.nama) }
            )
        }
    }
}

@Composable
fun DaftarBuku(
    keadaan: KatalogUiState,
    saatFavorit: (Buku) -> Unit,
    modifier: Modifier = Modifier,
    posisi: LazyListState = rememberLazyListState()
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        state = posisi,
        contentPadding = PaddingValues(bottom = 72.dp)
    ) {
        for ((kategori, daftar) in keadaan.perKategori) {
            stickyHeader(key = kategori, contentType = "judul") {
                Text(
                    text = "${kategori.nama} (${daftar.size})",
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    style = MaterialTheme.typography.titleSmall
                )
            }
            items(items = daftar, key = { it.id }, contentType = { "buku" }) { buku ->
                BarisBuku(
                    buku = buku,
                    favorit = buku.id in keadaan.favorit,
                    saatFavorit = { saatFavorit(buku) },
                    modifier = Modifier.animateItem()
                )
            }
        }
    }
}

@Composable
fun GridBuku(
    keadaan: KatalogUiState,
    saatFavorit: (Buku) -> Unit,
    modifier: Modifier = Modifier,
    posisi: LazyGridState = rememberLazyGridState()
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 150.dp),
        modifier = modifier.fillMaxSize(),
        state = posisi,
        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 72.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(items = keadaan.terlihat, key = { it.id }) { buku ->
            KartuBuku(
                buku = buku,
                favorit = buku.id in keadaan.favorit,
                saatFavorit = { saatFavorit(buku) },
                modifier = Modifier.animateItem()
            )
        }
    }
}

@Preview(name = "Daftar", heightDp = 720)
@Composable
private fun DaftarPreview() {
    KatalogBukuTheme {
        LayarKatalog(viewModel = remember { KatalogViewModel() })
    }
}

@Preview(name = "Grid", heightDp = 720)
@Composable
private fun GridPreview() {
    KatalogBukuTheme {
        LayarKatalog(modeGridAwal = true, viewModel = remember { KatalogViewModel() })
    }
}
