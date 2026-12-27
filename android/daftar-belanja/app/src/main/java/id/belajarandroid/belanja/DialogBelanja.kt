package id.belajarandroid.belanja

import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import id.belajarandroid.belanja.ui.theme.DaftarBelanjaTheme

@Composable
fun DialogHapusSemua(jumlah: Int, saatTutup: () -> Unit, saatHapus: () -> Unit) {
    AlertDialog(
        onDismissRequest = saatTutup,
        icon = { Icon(painter = painterResource(R.drawable.ic_sampah), contentDescription = null) },
        title = { Text(text = "Hapus semua barang?") },
        text = { Text(text = "$jumlah barang akan dihapus dan tidak bisa dikembalikan.") },
        confirmButton = {
            TextButton(
                onClick = saatHapus,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text(text = "Hapus semua")
            }
        },
        dismissButton = {
            TextButton(onClick = saatTutup) { Text(text = "Batal") }
        }
    )
}

@Composable
fun DialogTambah(saatTutup: () -> Unit, saatSimpan: (String) -> Unit) {
    var nama by rememberSaveable { mutableStateOf("") }
    val fokus = remember { FocusRequester() }

    LaunchedEffect(Unit) { fokus.requestFocus() }

    AlertDialog(
        onDismissRequest = saatTutup,
        title = { Text(text = "Tambah barang") },
        text = {
            OutlinedTextField(
                value = nama,
                onValueChange = { nama = it },
                modifier = Modifier.focusRequester(fokus),
                label = { Text(text = "Nama barang") },
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = { if (nama.isNotBlank()) saatSimpan(nama) }
                ),
                singleLine = true
            )
        },
        confirmButton = {
            TextButton(onClick = { saatSimpan(nama) }, enabled = nama.isNotBlank()) {
                Text(text = "Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = saatTutup) { Text(text = "Batal") }
        }
    )
}

@Preview(name = "Konfirmasi", widthDp = 360, heightDp = 360)
@Composable
private fun DialogHapusSemuaPreview() {
    DaftarBelanjaTheme {
        DialogHapusSemua(jumlah = 4, saatTutup = {}, saatHapus = {})
    }
}

@Preview(name = "Isian", widthDp = 360, heightDp = 800)
@Composable
private fun DialogTambahPreview() {
    DaftarBelanjaTheme {
        DialogTambah(saatTutup = {}, saatSimpan = {})
    }
}
