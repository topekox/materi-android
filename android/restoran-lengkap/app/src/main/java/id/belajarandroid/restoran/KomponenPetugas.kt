package id.belajarandroid.restoran

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/** Kerangka yang sama untuk dapur dan kasir: judul, tombol Keluar, tab, peringatan, dan kartu. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KerangkaPetugas(
    judul: String,
    tab: List<String>,
    dipilih: Int,
    peringatan: List<String>,
    saatPilih: (Int) -> Unit,
    saatKembali: () -> Unit,
    saatKeluar: () -> Unit,
    isi: LazyGridScope.() -> Unit
) {
    Scaffold(
        topBar = {
            BilahAtas(judul, saatKembali) {
                TextButton(onClick = saatKeluar) { Text(text = "Keluar") }
            }
        }
    ) { batas ->
        Column(modifier = Modifier.padding(batas)) {
            PrimaryTabRow(selectedTabIndex = dipilih) {
                tab.forEachIndexed { nomor, nama ->
                    Tab(
                        selected = nomor == dipilih,
                        onClick = { saatPilih(nomor) },
                        text = { Text(text = nama) }
                    )
                }
            }
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 300.dp),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                peringatan.forEach { teks -> selebarLayar { Peringatan(teks) } }
                isi()
            }
        }
    }
}

/** Satu item yang memenuhi semua kolom, misalnya judul bagian. */
fun LazyGridScope.selebarLayar(isi: @Composable () -> Unit) {
    item(span = { GridItemSpan(maxLineSpan) }) { isi() }
}

fun LazyGridScope.judulBagian(teks: String) = selebarLayar {
    Text(text = teks, style = MaterialTheme.typography.titleMedium)
}

@Composable
fun KartuPesanan(pesanan: Pesanan, tombol: String, aktif: Boolean, saatKlik: () -> Unit) {
    Card {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            Row {
                Text(
                    text = "Meja ${pesanan.meja}",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f)
                )
                Text(text = "No. ${pesanan.nomor}, pukul ${jam(pesanan.dibuat)}")
            }
            pesanan.item.forEach { item ->
                Column {
                    Text(text = "${item.jumlah} x ${item.nama}", style = MaterialTheme.typography.bodyLarge)
                    if (item.catatan.isNotEmpty()) {
                        Text(
                            text = "Catatan: ${item.catatan}",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
            Button(onClick = saatKlik, enabled = aktif, modifier = Modifier.fillMaxWidth()) {
                Text(text = tombol)
            }
        }
    }
}

/** Layar tidak mati sendiri selama composable ini tampil. */
@Composable
fun LayarTetapMenyala() {
    val view = LocalView.current
    DisposableEffect(view) {
        view.keepScreenOn = true
        onDispose { view.keepScreenOn = false }
    }
}
