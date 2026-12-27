package id.belajarandroid.bukutamu

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import id.belajarandroid.bukutamu.ui.theme.BukuTamuTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LayarProfil(
    pengguna: Pengguna,
    pengumumanAktif: Boolean,
    info: String?,
    hapus: KeadaanHapus,
    saatKembali: () -> Unit,
    saatUbahPengumuman: () -> Unit,
    saatInfoTampil: () -> Unit,
    saatKeluar: () -> Unit,
    saatBukaHapus: () -> Unit,
    saatTutupHapus: () -> Unit,
    saatHapusAkun: (sandi: String) -> Unit
) {
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(info) {
        if (info != null) {
            snackbar.showSnackbar(info)
            saatInfoTampil()
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = { Text(text = "Profil") },
                navigationIcon = {
                    IconButton(onClick = saatKembali) {
                        Icon(
                            painter = painterResource(R.drawable.ic_kembali),
                            contentDescription = "Kembali"
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbar) }
    ) { innerPadding ->
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Identitas(pengguna = pengguna)
            HorizontalDivider()
            SakelarPengumuman(aktif = pengumumanAktif, saatBerubah = saatUbahPengumuman)
            HorizontalDivider()
            OutlinedButton(onClick = saatKeluar, modifier = Modifier.fillMaxWidth()) {
                Text(text = "Keluar")
            }
            TextButton(
                onClick = saatBukaHapus,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text(text = "Hapus akun")
            }
        }
    }

    if (hapus.terbuka) {
        DialogHapusAkun(
            keadaan = hapus,
            saatBatal = saatTutupHapus,
            saatHapus = saatHapusAkun
        )
    }
}

@Composable
private fun Identitas(pengguna: Pengguna) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(96.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer)
        ) {
            Text(
                text = pengguna.nama.take(1).uppercase(),
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
        Text(text = pengguna.nama, style = MaterialTheme.typography.headlineSmall)
        Text(text = pengguna.email, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Seluruh barisnya bisa diketuk, bukan hanya sakelarnya. */
@Composable
private fun SakelarPengumuman(aktif: Boolean, saatBerubah: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(value = aktif, role = Role.Switch, onValueChange = { saatBerubah() })
            .padding(vertical = 8.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = "Pengumuman", style = MaterialTheme.typography.titleMedium)
            Text(
                text = "Terima notifikasi dari pengelola Buku Tamu",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(checked = aktif, onCheckedChange = null)
    }
}

@Composable
private fun DialogHapusAkun(
    keadaan: KeadaanHapus,
    saatBatal: () -> Unit,
    saatHapus: (sandi: String) -> Unit
) {
    // Sengaja bukan rememberSaveable: kata sandi tidak boleh ikut tersimpan.
    var sandi by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = saatBatal,
        title = { Text(text = "Hapus akun?") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(
                    text = "Akun dan semua pesanmu dihapus selamanya. " +
                        "Tulis kata sandi untuk melanjutkan."
                )
                OutlinedTextField(
                    value = sandi,
                    onValueChange = { sandi = it },
                    label = { Text(text = "Kata sandi") },
                    enabled = !keadaan.sedangProses,
                    isError = keadaan.pesan != null,
                    supportingText = keadaan.pesan?.let { { Text(text = it) } },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    )
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { saatHapus(sandi) },
                enabled = sandi.isNotEmpty() && !keadaan.sedangProses,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text(text = if (keadaan.sedangProses) "Menghapus…" else "Hapus selamanya")
            }
        },
        dismissButton = {
            TextButton(onClick = saatBatal, enabled = !keadaan.sedangProses) {
                Text(text = "Batal")
            }
        }
    )
}

@Composable
private fun Contoh(aktif: Boolean = false, hapus: KeadaanHapus = KeadaanHapus()) {
    BukuTamuTheme(dynamicColor = false) {
        LayarProfil(
            pengguna = Pengguna(id = "1", nama = "Ani", email = "ani@example.com"),
            pengumumanAktif = aktif,
            info = null,
            hapus = hapus,
            saatKembali = {},
            saatUbahPengumuman = {},
            saatInfoTampil = {},
            saatKeluar = {},
            saatBukaHapus = {},
            saatTutupHapus = {},
            saatHapusAkun = {}
        )
    }
}

@Preview(name = "Profil", widthDp = 360, heightDp = 800)
@Composable
private fun ProfilPreview() = Contoh(aktif = true)

@Preview(name = "Hapus akun", widthDp = 360, heightDp = 800)
@Composable
private fun HapusPreview() =
    Contoh(hapus = KeadaanHapus(terbuka = true, pesan = "Kata sandi salah."))
