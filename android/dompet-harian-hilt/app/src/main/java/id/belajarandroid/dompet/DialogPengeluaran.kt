package id.belajarandroid.dompet

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

/** [awal] null berarti menambah data baru. */
@Composable
fun DialogPengeluaran(
    awal: Pengeluaran?,
    daftarKategori: List<KategoriDenganTotal>,
    saatSimpan: (Pengeluaran) -> Unit,
    saatTutup: () -> Unit
) {
    var nama by rememberSaveable { mutableStateOf(awal?.nama ?: "") }
    var jumlah by rememberSaveable { mutableStateOf(awal?.jumlah?.toString() ?: "") }
    var catatan by rememberSaveable { mutableStateOf(awal?.catatan ?: "") }
    var kategoriId by rememberSaveable {
        mutableStateOf(awal?.kategoriId ?: daftarKategori.first().id)
    }
    val angka = jumlah.toLongOrNull() ?: 0

    AlertDialog(
        onDismissRequest = saatTutup,
        title = { Text(text = if (awal == null) "Tambah pengeluaran" else "Ubah pengeluaran") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = nama,
                    onValueChange = { nama = it },
                    label = { Text(text = "Nama") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences
                    )
                )
                OutlinedTextField(
                    value = jumlah,
                    onValueChange = { baru -> jumlah = baru.filter { it in '0'..'9' }.take(9) },
                    label = { Text(text = "Jumlah") },
                    prefix = { Text(text = "Rp") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                OutlinedTextField(
                    value = catatan,
                    onValueChange = { catatan = it },
                    label = { Text(text = "Catatan (boleh kosong)") },
                    singleLine = true
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (pilihan in daftarKategori) {
                        FilterChip(
                            selected = pilihan.id == kategoriId,
                            onClick = { kategoriId = pilihan.id },
                            label = { Text(text = pilihan.nama) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    saatSimpan(
                        Pengeluaran(
                            id = awal?.id ?: 0,
                            nama = nama.trim(),
                            jumlah = angka,
                            waktu = awal?.waktu ?: System.currentTimeMillis(),
                            catatan = catatan.trim(),
                            kategoriId = kategoriId
                        )
                    )
                },
                enabled = nama.isNotBlank() && angka > 0
            ) {
                Text(text = "Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = saatTutup) { Text(text = "Batal") }
        }
    )
}
