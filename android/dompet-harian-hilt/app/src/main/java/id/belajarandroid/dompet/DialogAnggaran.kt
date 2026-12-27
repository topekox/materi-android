package id.belajarandroid.dompet

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.KeyboardType

@Composable
fun DialogAnggaran(awal: Long, saatSimpan: (Long) -> Unit, saatTutup: () -> Unit) {
    var jumlah by rememberSaveable { mutableStateOf(if (awal == 0L) "" else awal.toString()) }

    AlertDialog(
        onDismissRequest = saatTutup,
        title = { Text(text = "Anggaran bulanan") },
        text = {
            OutlinedTextField(
                value = jumlah,
                onValueChange = { baru -> jumlah = baru.filter { it in '0'..'9' }.take(9) },
                label = { Text(text = "Jumlah") },
                prefix = { Text(text = "Rp") },
                supportingText = { Text(text = "Kosongkan untuk menghapus anggaran") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
        },
        confirmButton = {
            TextButton(onClick = { saatSimpan(jumlah.toLongOrNull() ?: 0) }) {
                Text(text = "Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = saatTutup) { Text(text = "Batal") }
        }
    )
}
