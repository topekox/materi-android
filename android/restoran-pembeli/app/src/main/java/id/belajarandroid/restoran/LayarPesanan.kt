package id.belajarandroid.restoran

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.belajarandroid.restoran.ui.theme.RestoranTheme

@Composable
fun LayarPesanan(saatKembali: () -> Unit, viewModel: PesananViewModel = hiltViewModel()) {
    val pesanan by viewModel.pesanan.collectAsStateWithLifecycle()

    SelamaTerlihat { viewModel.pantau() }
    IsiLayarPesanan(
        pesanan = pesanan,
        terhubung = viewModel.terhubung,
        masalah = viewModel.masalah,
        saatKembali = saatKembali,
        saatBatalkan = viewModel::batalkan
    )
}

@Composable
private fun IsiLayarPesanan(
    pesanan: Pesanan?,
    terhubung: Boolean,
    masalah: String?,
    saatKembali: () -> Unit,
    saatBatalkan: () -> Unit
) {
    var konfirmasi by rememberSaveable { mutableStateOf(false) }
    val judul = pesanan?.let { "Pesanan ${it.nomor}, meja ${it.meja}" } ?: "Pesanan"

    Scaffold(topBar = { BilahAtas(judul, saatKembali) }) { batas ->
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(batas)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            if (masalah != null) Peringatan(masalah)
            if (!terhubung) Peringatan("$TIDAK_TERHUBUNG Status di bawah mungkin sudah berubah.")
            if (pesanan == null) return@Column

            DaftarLangkah(pesanan.status)
            HorizontalDivider()
            pesanan.item.forEach { BarisItem(it) }
            HorizontalDivider()
            BarisTotal("Total", pesanan.total)
            if (pesanan.status == Status.DIHIDANGKAN) Text(text = "Selamat makan! Bayar di kasir saat selesai.")
            if (pesanan.status == Status.BARU) {
                OutlinedButton(onClick = { konfirmasi = true }, modifier = Modifier.fillMaxWidth()) {
                    Text(text = "Batalkan pesanan")
                }
            }
        }
    }

    if (konfirmasi) {
        AlertDialog(
            onDismissRequest = { konfirmasi = false },
            title = { Text(text = "Batalkan pesanan ini?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        konfirmasi = false
                        saatBatalkan()
                    }
                ) { Text(text = "Ya, batalkan") }
            },
            dismissButton = { TextButton(onClick = { konfirmasi = false }) { Text(text = "Tidak") } }
        )
    }
}

@Composable
private fun DaftarLangkah(sekarang: Status) {
    if (sekarang == Status.DIBATALKAN) {
        Peringatan("Pesanan ini sudah dibatalkan.")
        return
    }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Status.entries.filter { it != Status.DIBATALKAN }.forEach { langkah ->
            val dilewati = langkah <= sekarang
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .background(
                            color = if (dilewati) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outlineVariant
                            },
                            shape = CircleShape
                        )
                )
                Text(
                    text = langkah.label,
                    fontWeight = if (langkah == sekarang) FontWeight.Bold else null,
                    color = if (dilewati) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.padding(start = 12.dp)
                )
            }
        }
    }
}

@Composable
private fun BarisItem(item: ItemPesanan) {
    Row {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = "${item.jumlah} x ${item.nama}")
            if (item.catatan.isNotEmpty()) {
                Text(text = item.catatan, style = MaterialTheme.typography.bodySmall)
            }
        }
        Text(text = rupiah(item.harga * item.jumlah))
    }
}

val contohPesanan = Pesanan(
    id = "contoh",
    nomor = 7,
    meja = 5,
    item = listOf(
        ItemPesanan(1, "Nasi Goreng", 25_000, 2, "Tidak pedas"),
        ItemPesanan(5, "Es Teh", 6_000, 1, "")
    ),
    total = 56_000,
    status = Status.DIMASAK,
    dibuat = 0
)

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun LayarPesananPreview() {
    RestoranTheme(dynamicColor = false) {
        IsiLayarPesanan(contohPesanan, terhubung = true, masalah = null, saatKembali = {}, saatBatalkan = {})
    }
}
