package id.belajarandroid.kuis

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import id.belajarandroid.kuis.ui.theme.GameKuisTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LayarBeranda(
    pengguna: Pengguna,
    peringkat: KeadaanPeringkat,
    saatMulai: () -> Unit,
    saatCobaLagi: () -> Unit,
    saatKeluar: () -> Unit
) {
    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = { Text(text = "Game Kuis") },
                actions = { TextButton(onClick = saatKeluar) { Text(text = "Keluar") } }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            item { Ajakan(nama = pengguna.nama, saatMulai = saatMulai) }
            item {
                Text(
                    text = "Papan peringkat",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier
                        .padding(top = 16.dp)
                        .semantics { heading() }
                )
            }
            when (peringkat) {
                KeadaanPeringkat.Memuat -> item {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
                KeadaanPeringkat.Gagal -> item {
                    Text(text = "Peringkat tidak bisa dibaca.")
                    TextButton(onClick = saatCobaLagi) { Text(text = "Coba lagi") }
                }
                is KeadaanPeringkat.Ada -> {
                    if (peringkat.daftar.isEmpty()) {
                        item { Text(text = "Belum ada skor. Jadilah yang pertama!") }
                    }
                    itemsIndexed(peringkat.daftar, key = { _, skor -> skor.uid }) { i, skor ->
                        BarisSkor(
                            urutan = i + 1,
                            skor = skor,
                            milikku = skor.uid == pengguna.id,
                            modifier = Modifier.animateItem()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Ajakan(nama: String, saatMulai: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(text = "Halo, $nama!", style = MaterialTheme.typography.headlineSmall)
        Text(
            text = "$JUMLAH_SOAL soal, masing-masing $DETIK_PER_SOAL detik. " +
                "Makin cepat menjawab, makin tinggi nilainya."
        )
        Button(onClick = saatMulai, modifier = Modifier.fillMaxWidth()) {
            Text(text = "Mulai")
        }
    }
}

@Composable
private fun BarisSkor(
    urutan: Int,
    skor: Skor,
    milikku: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (milikku) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
        shape = MaterialTheme.shapes.medium,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .semantics(mergeDescendants = true) {} // Dibacakan sebagai satu baris.
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Text(text = "$urutan", modifier = Modifier.width(32.dp))
            Text(
                text = if (milikku) "${skor.nama} (kamu)" else skor.nama,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Text(text = "${skor.nilai}", fontWeight = FontWeight.Bold)
        }
    }
}

private val ani = Pengguna(id = "1", nama = "Ani", email = "ani@example.com")

@Composable
private fun Contoh(peringkat: KeadaanPeringkat) {
    GameKuisTheme(dynamicColor = false) {
        LayarBeranda(
            pengguna = ani,
            peringkat = peringkat,
            saatMulai = {},
            saatCobaLagi = {},
            saatKeluar = {}
        )
    }
}

@Preview(name = "Ada", widthDp = 360, heightDp = 640)
@Composable
private fun AdaPreview() = Contoh(
    KeadaanPeringkat.Ada(
        listOf(
            Skor(uid = "2", nama = "Budi", nilai = 1390, waktu = 1),
            Skor(uid = "1", nama = "Ani", nilai = 1215, waktu = 2),
            Skor(uid = "3", nama = "Citra", nilai = 860, waktu = 3)
        )
    )
)

@Preview(name = "Gagal", widthDp = 360, heightDp = 640)
@Composable
private fun GagalPreview() = Contoh(KeadaanPeringkat.Gagal)
