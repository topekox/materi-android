package id.belajarandroid.restoran

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.belajarandroid.restoran.ui.theme.RestoranTheme

@Composable
fun LayarKeranjang(
    saatKembali: () -> Unit,
    saatDipesan: (String) -> Unit,
    viewModel: KeranjangViewModel = hiltViewModel()
) {
    val isi by viewModel.isi.collectAsStateWithLifecycle()
    val pengiriman by viewModel.pengiriman.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel.idPesananBaru) { viewModel.idPesananBaru?.let(saatDipesan) }

    IsiLayarKeranjang(
        isi = isi,
        pengiriman = pengiriman,
        mengirim = viewModel.mengirim,
        masalah = viewModel.masalah,
        saatKembali = saatKembali,
        saatUbahJumlah = viewModel::ubahJumlah,
        saatUbahCatatan = viewModel::ubahCatatan,
        saatPesan = viewModel::pesan
    )
}

@Composable
private fun IsiLayarKeranjang(
    isi: List<IsiKeranjang>?,
    pengiriman: Pengiriman?,
    mengirim: Boolean,
    masalah: String?,
    saatKembali: () -> Unit,
    saatUbahJumlah: (Int, Int) -> Unit,
    saatUbahCatatan: (Int, String) -> Unit,
    saatPesan: (Int) -> Unit
) {
    var teksMeja by rememberSaveable { mutableStateOf("") }
    var dicatat by rememberSaveable { mutableStateOf<Int?>(null) }
    val terkunci = pengiriman != null || mengirim
    val meja = pengiriman?.meja ?: teksMeja.toIntOrNull()?.takeIf { it in 1..JUMLAH_MEJA }

    Scaffold(topBar = { BilahAtas("Keranjang", saatKembali) }) { batas ->
        if (isi == null) return@Scaffold
        if (isi.isEmpty()) {
            Text(
                text = "Keranjangmu masih kosong. Pilih menu dulu.",
                modifier = Modifier
                    .padding(batas)
                    .padding(24.dp)
            )
            return@Scaffold
        }
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(batas)
                .imePadding()
        ) {
            items(isi, key = { it.menu.id }) { baris ->
                BarisKeranjang(
                    baris = baris,
                    aktif = !terkunci,
                    saatUbah = { saatUbahJumlah(baris.menu.id, it) },
                    saatCatatan = { dicatat = baris.menu.id }
                )
                HorizontalDivider(modifier = Modifier.padding(top = 12.dp))
            }
            item {
                OutlinedTextField(
                    value = pengiriman?.meja?.toString() ?: teksMeja,
                    onValueChange = { baru -> teksMeja = baru.filter { it.isDigit() }.take(2) },
                    label = { Text(text = "Nomor meja") },
                    supportingText = { Text(text = "Lihat angka di mejamu, 1 sampai $JUMLAH_MEJA") },
                    isError = teksMeja.isNotEmpty() && meja == null,
                    enabled = !terkunci,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (masalah != null) Peringatan(masalah)
                    if (pengiriman != null && !mengirim) {
                        Peringatan(
                            "Kami belum tahu apakah pesananmu sampai ke dapur. Ketuk Kirim ulang. " +
                                "Tenang, pesananmu tidak akan menjadi dua."
                        )
                    }
                    BarisTotal("Total", isi.sumOf { it.subtotal })
                    // Kirim ulang selalu boleh: server yang memutuskan nasib pesanannya.
                    val siapDikirim = pengiriman != null || isi.all { it.menu.tersedia }
                    Button(
                        onClick = { meja?.let(saatPesan) },
                        enabled = !mengirim && meja != null && siapDikirim,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = when {
                                mengirim -> "Mengirim…"
                                pengiriman != null -> "Kirim ulang"
                                else -> "Pesan sekarang"
                            }
                        )
                    }
                }
            }
        }
    }

    isi?.find { it.menu.id == dicatat }?.let { baris ->
        DialogCatatan(
            baris = baris,
            saatTutup = { dicatat = null },
            saatSimpan = {
                saatUbahCatatan(baris.menu.id, it)
                dicatat = null
            }
        )
    }
}

@Composable
private fun BarisKeranjang(
    baris: IsiKeranjang,
    aktif: Boolean,
    saatUbah: (Int) -> Unit,
    saatCatatan: () -> Unit
) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = baris.menu.nama, style = MaterialTheme.typography.titleMedium)
                Text(text = rupiah(baris.subtotal))
            }
            PengaturJumlah(baris.menu, baris.jumlah, aktif, saatUbah)
        }
        if (!baris.menu.tersedia) {
            Text(text = "Sudah habis. Hapus dulu dari keranjang.", color = MaterialTheme.colorScheme.error)
        }
        TextButton(onClick = saatCatatan, enabled = aktif) {
            Text(text = baris.catatan.ifEmpty { "Tambah catatan" })
        }
    }
}

@Composable
fun BarisTotal(label: String, jumlah: Long) {
    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
        Text(text = label, style = MaterialTheme.typography.titleLarge)
        Text(text = rupiah(jumlah), style = MaterialTheme.typography.titleLarge)
    }
}

@Composable
private fun DialogCatatan(baris: IsiKeranjang, saatTutup: () -> Unit, saatSimpan: (String) -> Unit) {
    var teks by rememberSaveable { mutableStateOf(baris.catatan) }

    AlertDialog(
        onDismissRequest = saatTutup,
        title = { Text(text = "Catatan untuk ${baris.menu.nama}") },
        text = {
            OutlinedTextField(
                value = teks,
                onValueChange = { teks = it.take(100) },
                label = { Text(text = "Misalnya: tidak pedas") },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
            )
        },
        confirmButton = { TextButton(onClick = { saatSimpan(teks) }) { Text(text = "Simpan") } },
        dismissButton = { TextButton(onClick = saatTutup) { Text(text = "Batal") } }
    )
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun LayarKeranjangPreview() {
    RestoranTheme(dynamicColor = false) {
        IsiLayarKeranjang(
            isi = listOf(
                IsiKeranjang(contohMenu[0], 2, "Tidak pedas"),
                IsiKeranjang(contohMenu[3], 1, "")
            ),
            pengiriman = null,
            mengirim = false,
            masalah = null,
            saatKembali = {},
            saatUbahJumlah = { _, _ -> },
            saatUbahCatatan = { _, _ -> },
            saatPesan = {}
        )
    }
}
