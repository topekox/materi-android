package id.belajarandroid.resep

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import id.belajarandroid.resep.ui.theme.ResepDapurTheme

@Composable
fun DaftarResep(
    daftar: List<Resep>,
    saatDipilih: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    if (daftar.isEmpty()) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(text = "Belum ada resep favorit.")
        }
        return
    }

    LazyColumn(modifier = modifier.fillMaxSize()) {
        items(items = daftar, key = { it.id }) { resep ->
            ListItem(
                headlineContent = { Text(text = resep.nama) },
                supportingContent = { Text(text = "${resep.menit} menit") },
                modifier = Modifier.clickable { saatDipilih(resep.id) }
            )
        }
    }
}

@Composable
fun LayarDetail(
    resep: Resep,
    favorit: Boolean,
    saatFavorit: () -> Unit,
    saatMasak: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = resep.nama,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.headlineSmall
            )
            IconToggleButton(checked = favorit, onCheckedChange = { saatFavorit() }) {
                Icon(
                    painter = painterResource(
                        if (favorit) R.drawable.ic_favorit else R.drawable.ic_favorit_garis
                    ),
                    contentDescription = "Favorit"
                )
            }
        }
        Text(text = "${resep.menit} menit, ${resep.langkah.size} langkah")
        Text(text = "Bahan", style = MaterialTheme.typography.titleMedium)
        for (bahan in resep.bahan) {
            Text(text = "• $bahan")
        }
        Button(onClick = saatMasak, modifier = Modifier.fillMaxWidth()) {
            Text(text = "Mulai memasak")
        }
    }
}

@Composable
fun LayarMasak(resep: Resep, saatSelesai: () -> Unit, modifier: Modifier = Modifier) {
    var nomor by rememberSaveable { mutableIntStateOf(0) }
    val terakhir = nomor == resep.langkah.lastIndex

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        LinearProgressIndicator(
            progress = { (nomor + 1f) / resep.langkah.size },
            modifier = Modifier.fillMaxWidth()
        )
        Text(text = "Langkah ${nomor + 1} dari ${resep.langkah.size}")
        Text(
            text = resep.langkah[nomor],
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            style = MaterialTheme.typography.headlineSmall
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(
                onClick = { nomor-- },
                modifier = Modifier.weight(1f),
                enabled = nomor > 0
            ) {
                Text(text = "Sebelumnya")
            }
            Button(
                onClick = { if (terakhir) saatSelesai() else nomor++ },
                modifier = Modifier.weight(1f)
            ) {
                Text(text = if (terakhir) "Selesai" else "Berikutnya")
            }
        }
    }
}

@Preview(name = "Detail", heightDp = 480)
@Composable
private fun LayarDetailPreview() {
    ResepDapurTheme {
        Surface {
            LayarDetail(resep = semuaResep[1], favorit = true, saatFavorit = {}, saatMasak = {})
        }
    }
}

@Preview(name = "Masak", heightDp = 480)
@Composable
private fun LayarMasakPreview() {
    ResepDapurTheme {
        Surface {
            LayarMasak(resep = semuaResep[1], saatSelesai = {})
        }
    }
}
