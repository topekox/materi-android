package id.belajarandroid.restoran

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import id.belajarandroid.restoran.ui.theme.RestoranTheme

@Composable
fun LayarKasir(
    saatKembali: () -> Unit,
    viewModel: KasirViewModel = hiltViewModel(),
    masuk: MasukViewModel = hiltViewModel()
) {
    SelamaTerlihat { viewModel.pantau() }
    IsiLayarKasir(
        pesanan = viewModel.pesanan,
        aktif = !viewModel.sibuk,
        peringatan = listOfNotNull(
            "$TIDAK_TERHUBUNG Daftar di bawah mungkin sudah berubah.".takeIf { !viewModel.terhubung },
            viewModel.masalah.takeIf { viewModel.terhubung }
        ),
        saatHidangkan = viewModel::hidangkan,
        saatBayar = viewModel::mulaiBayar,
        saatKembali = saatKembali,
        saatKeluar = masuk::keluar
    )
    viewModel.proses?.let {
        if (it.struk != null) {
            DialogStruk(it.struk, saatTutup = viewModel::tutup)
        } else {
            DialogBayar(
                proses = it,
                saatUbahUang = viewModel::ubahUang,
                saatBayar = viewModel::bayar,
                saatPeriksa = viewModel::periksa,
                saatTutup = viewModel::tutup
            )
        }
    }
}

@Composable
private fun IsiLayarKasir(
    pesanan: List<Pesanan>?,
    aktif: Boolean,
    peringatan: List<String>,
    saatHidangkan: (Pesanan) -> Unit,
    saatBayar: (Tagihan) -> Unit,
    saatKembali: () -> Unit,
    saatKeluar: () -> Unit
) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val siap = pesanan.orEmpty().filter { it.status == Status.SIAP }
    val tagihan = susunTagihan(pesanan.orEmpty())

    KerangkaPetugas(
        judul = "Kasir",
        tab = listOf("Hidangkan (${siap.size})", "Bayar (${tagihan.size})"),
        dipilih = tab,
        peringatan = peringatan,
        saatPilih = { tab = it },
        saatKembali = saatKembali,
        saatKeluar = saatKeluar
    ) {
        when {
            pesanan == null -> Unit
            tab == 0 -> {
                if (siap.isEmpty()) selebarLayar { Text(text = "Belum ada pesanan yang siap diantar.") }
                items(siap, key = { it.id }) {
                    KartuPesanan(it, "Sudah dihidangkan", aktif) { saatHidangkan(it) }
                }
            }
            else -> {
                if (tagihan.isEmpty()) selebarLayar { Text(text = "Belum ada meja yang perlu membayar.") }
                items(tagihan, key = { it.meja }) { KartuTagihan(it) { saatBayar(it) } }
            }
        }
    }
}

@Composable
private fun KartuTagihan(tagihan: Tagihan, saatBayar: () -> Unit) {
    Card {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            Text(text = "Meja ${tagihan.meja}", style = MaterialTheme.typography.titleLarge)
            tagihan.pesanan.forEach { pesanan ->
                Text(text = "Pesanan ${pesanan.nomor}: ${rupiah(pesanan.total)}")
            }
            if (tagihan.belumDihidangkan > 0) {
                Text(
                    text = "Masih ada ${tagihan.belumDihidangkan} pesanan yang belum dihidangkan.",
                    color = MaterialTheme.colorScheme.error
                )
            }
            BarisTotal("Total", tagihan.total)
            Button(onClick = saatBayar, modifier = Modifier.fillMaxWidth()) { Text(text = "Bayar") }
        }
    }
}

@Composable
private fun DialogBayar(
    proses: ProsesBayar,
    saatUbahUang: (Long) -> Unit,
    saatBayar: () -> Unit,
    saatPeriksa: () -> Unit,
    saatTutup: () -> Unit
) {
    val bolehDiubah = !proses.mengirim && !proses.belumPasti

    AlertDialog(
        onDismissRequest = { if (bolehDiubah) saatTutup() },
        title = { Text(text = "Meja ${proses.tagihan.meja}: ${rupiah(proses.tagihan.total)}") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                if (proses.masalah != null) Peringatan(proses.masalah)
                if (proses.belumPasti) {
                    Peringatan("Belum tahu apakah pembayaran ini sudah tercatat. Jangan meminta uang lagi, ketuk Periksa.")
                }
                OutlinedTextField(
                    value = if (proses.uang == 0L) "" else proses.uang.toString(),
                    onValueChange = { baru ->
                        saatUbahUang(baru.filter { it.isDigit() }.take(9).toLongOrNull() ?: 0)
                    },
                    label = { Text(text = "Uang diterima") },
                    prefix = { Text(text = "Rp") },
                    enabled = bolehDiubah,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    pilihanUang(proses.tagihan.total).forEach { uang ->
                        FilterChip(
                            selected = uang == proses.uang,
                            onClick = { saatUbahUang(uang) },
                            enabled = bolehDiubah,
                            label = { Text(text = if (uang == proses.tagihan.total) "Uang pas" else rupiah(uang)) }
                        )
                    }
                }
                Text(
                    text = when {
                        proses.uang == 0L -> "Isi uang yang diterima."
                        proses.kembalian < 0 -> "Kurang ${rupiah(-proses.kembalian)}"
                        else -> "Kembalian ${rupiah(proses.kembalian)}"
                    },
                    style = MaterialTheme.typography.titleMedium
                )
            }
        },
        confirmButton = {
            Button(
                onClick = if (proses.belumPasti) saatPeriksa else saatBayar,
                enabled = !proses.mengirim && proses.kembalian >= 0
            ) {
                Text(
                    text = when {
                        proses.mengirim -> "Mengirim…"
                        proses.belumPasti -> "Periksa"
                        else -> "Terima pembayaran"
                    }
                )
            }
        },
        dismissButton = {
            TextButton(onClick = saatTutup, enabled = bolehDiubah) { Text(text = "Batal") }
        }
    )
}

@Composable
private fun DialogStruk(struk: Struk, saatTutup: () -> Unit) {
    AlertDialog(
        onDismissRequest = {},
        title = { Text(text = "Meja ${struk.meja} lunas") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = "Total ${rupiah(struk.total)}")
                Text(text = "Uang ${rupiah(struk.uang)}")
                Text(
                    text = "Kembalian ${rupiah(struk.kembalian)}",
                    style = MaterialTheme.typography.titleLarge
                )
            }
        },
        confirmButton = { Button(onClick = saatTutup) { Text(text = "Selesai") } }
    )
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun LayarKasirPreview() {
    RestoranTheme(dynamicColor = false) {
        IsiLayarKasir(
            pesanan = listOf(contohPesanan.copy(status = Status.SIAP)),
            aktif = true,
            peringatan = emptyList(),
            saatHidangkan = {},
            saatBayar = {},
            saatKembali = {},
            saatKeluar = {}
        )
    }
}

@Preview(widthDp = 360, heightDp = 720)
@Composable
private fun DialogBayarPreview() {
    RestoranTheme(dynamicColor = false) {
        DialogBayar(
            proses = ProsesBayar(
                tagihan = Tagihan(5, listOf(contohPesanan.copy(status = Status.DIHIDANGKAN)), 0),
                uang = 100_000
            ),
            saatUbahUang = {},
            saatBayar = {},
            saatPeriksa = {},
            saatTutup = {}
        )
    }
}
