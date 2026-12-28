package id.belajarandroid.restoran

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.belajarandroid.restoran.ui.theme.RestoranTheme

/** Satu alamat, tiga kemungkinan isi: tergantung siapa yang sedang masuk. */
@Composable
fun LayarPetugas(saatKembali: () -> Unit, viewModel: MasukViewModel = hiltViewModel()) {
    val keadaan by viewModel.keadaan.collectAsStateWithLifecycle()

    when (keadaan.petugas?.peran) {
        Peran.DAPUR -> LayarDapur(saatKembali)
        Peran.KASIR -> LayarKasir(saatKembali)
        null -> IsiLayarMasuk(
            pin = viewModel.pin,
            mengirim = viewModel.mengirim,
            masalah = viewModel.masalah
                ?: "Sesi berakhir karena server dinyalakan ulang. Masuk lagi.".takeIf { keadaan.habis },
            saatKembali = saatKembali,
            saatUbahPin = viewModel::ubahPin,
            saatMasuk = viewModel::masuk
        )
    }
}

@Composable
private fun IsiLayarMasuk(
    pin: String,
    mengirim: Boolean,
    masalah: String?,
    saatKembali: () -> Unit,
    saatUbahPin: (String) -> Unit,
    saatMasuk: () -> Unit
) {
    Scaffold(topBar = { BilahAtas("Masuk sebagai petugas", saatKembali) }) { batas ->
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(batas)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            if (masalah != null) Peringatan(masalah)
            OutlinedTextField(
                value = pin,
                onValueChange = saatUbahPin,
                label = { Text(text = "PIN") },
                supportingText = { Text(text = "$PANJANG_PIN angka. PIN menentukan kamu masuk ke dapur atau kasir.") },
                enabled = !mengirim,
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.NumberPassword,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(onDone = { saatMasuk() }),
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = saatMasuk,
                enabled = !mengirim && pin.length == PANJANG_PIN,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = if (mengirim) "Memeriksa…" else "Masuk")
            }
        }
    }
}

@Preview(widthDp = 360, heightDp = 720)
@Composable
private fun LayarMasukPreview() {
    RestoranTheme(dynamicColor = false) {
        IsiLayarMasuk(
            pin = "123456",
            mengirim = false,
            masalah = null,
            saatKembali = {},
            saatUbahPin = {},
            saatMasuk = {}
        )
    }
}
