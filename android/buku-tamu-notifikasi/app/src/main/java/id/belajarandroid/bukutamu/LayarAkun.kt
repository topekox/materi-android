package id.belajarandroid.bukutamu

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import id.belajarandroid.bukutamu.ui.theme.BukuTamuTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LayarAkun(
    keadaan: KeadaanAkun,
    saatUbahIsian: (IsianAkun) -> Unit,
    saatKirim: () -> Unit,
    saatLupaSandi: () -> Unit,
    saatGantiMode: () -> Unit
) {
    val isian = keadaan.isian
    val judul = if (isian.mendaftar) "Daftar" else "Masuk"

    Scaffold(
        // safeDrawing ikut menghitung keyboard, jadi tombol tidak tertutup.
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = { TopAppBar(title = { Text(text = "$judul ke Buku Tamu") }) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (isian.mendaftar) {
                KolomIsian(
                    nilai = isian.nama,
                    saatBerubah = { saatUbahIsian(isian.copy(nama = it)) },
                    label = "Nama",
                    kesalahan = isian.kesalahanNama.takeIf { keadaan.sudahDikirim },
                    jenis = ContentType.PersonFullName,
                    keyboard = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next
                    )
                )
            }
            KolomIsian(
                nilai = isian.email,
                saatBerubah = { saatUbahIsian(isian.copy(email = it)) },
                label = "Email",
                kesalahan = isian.kesalahanEmail.takeIf { keadaan.sudahDikirim },
                jenis = ContentType.EmailAddress,
                keyboard = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                )
            )
            KolomSandi(
                isian = isian,
                saatBerubah = { saatUbahIsian(isian.copy(sandi = it)) },
                kesalahan = isian.kesalahanSandi.takeIf { keadaan.sudahDikirim },
                saatSelesai = saatKirim
            )
            keadaan.pesan?.let { Text(text = it) }
            if (keadaan.sedangProses) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
            Button(
                onClick = saatKirim,
                enabled = !keadaan.sedangProses,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = judul)
            }
            TextButton(onClick = saatGantiMode, enabled = !keadaan.sedangProses) {
                Text(
                    text = if (isian.mendaftar) {
                        "Sudah punya akun? Masuk"
                    } else {
                        "Belum punya akun? Daftar"
                    }
                )
            }
            if (!isian.mendaftar) {
                TextButton(onClick = saatLupaSandi, enabled = !keadaan.sedangProses) {
                    Text(text = "Lupa kata sandi")
                }
            }
        }
    }
}

@Composable
private fun KolomIsian(
    nilai: String,
    saatBerubah: (String) -> Unit,
    label: String,
    kesalahan: String?,
    jenis: ContentType,
    keyboard: KeyboardOptions
) {
    OutlinedTextField(
        value = nilai,
        onValueChange = saatBerubah,
        label = { Text(text = label) },
        isError = kesalahan != null,
        supportingText = kesalahan?.let { { Text(text = it) } },
        singleLine = true,
        keyboardOptions = keyboard,
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentType = jenis }
    )
}

@Composable
private fun KolomSandi(
    isian: IsianAkun,
    saatBerubah: (String) -> Unit,
    kesalahan: String?,
    saatSelesai: () -> Unit
) {
    var terlihat by remember { mutableStateOf(false) }

    OutlinedTextField(
        value = isian.sandi,
        onValueChange = saatBerubah,
        label = { Text(text = "Kata sandi") },
        isError = kesalahan != null,
        supportingText = kesalahan?.let { { Text(text = it) } },
        singleLine = true,
        visualTransformation = if (terlihat) {
            VisualTransformation.None
        } else {
            PasswordVisualTransformation()
        },
        trailingIcon = {
            IconButton(onClick = { terlihat = !terlihat }) {
                Icon(
                    painter = painterResource(
                        if (terlihat) R.drawable.ic_sembunyi else R.drawable.ic_lihat
                    ),
                    contentDescription = if (terlihat) {
                        "Sembunyikan kata sandi"
                    } else {
                        "Tampilkan kata sandi"
                    }
                )
            }
        },
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Done
        ),
        keyboardActions = KeyboardActions(onDone = { saatSelesai() }),
        modifier = Modifier
            .fillMaxWidth()
            .semantics {
                contentType =
                    if (isian.mendaftar) ContentType.NewPassword else ContentType.Password
            }
    )
}

@Composable
private fun Contoh(keadaan: KeadaanAkun) {
    BukuTamuTheme(dynamicColor = false) {
        LayarAkun(
            keadaan = keadaan,
            saatUbahIsian = {},
            saatKirim = {},
            saatLupaSandi = {},
            saatGantiMode = {}
        )
    }
}

private val contohIsian = IsianAkun(email = "ani@example.com", sandi = "contoh-saja")

@Preview(name = "Masuk", widthDp = 360, heightDp = 720)
@Composable
private fun MasukPreview() = Contoh(KeadaanAkun())

@Preview(name = "Salah", widthDp = 360, heightDp = 720)
@Composable
private fun SalahPreview() =
    Contoh(KeadaanAkun(isian = contohIsian, pesan = "Email atau kata sandi salah."))

@Preview(name = "Daftar", widthDp = 360, heightDp = 720)
@Composable
private fun DaftarPreview() =
    Contoh(KeadaanAkun(isian = IsianAkun(mendaftar = true), sudahDikirim = true))

@Preview(name = "Proses", widthDp = 360, heightDp = 720)
@Composable
private fun ProsesPreview() =
    Contoh(KeadaanAkun(isian = contohIsian, sedangProses = true))
