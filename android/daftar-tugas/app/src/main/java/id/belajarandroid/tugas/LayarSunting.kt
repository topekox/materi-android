package id.belajarandroid.tugas

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import id.belajarandroid.tugas.ui.theme.DaftarTugasTheme

@Composable
fun LayarSunting(
    saatKembali: () -> Unit,
    saatHapus: (Tugas) -> Unit,
    viewModel: SuntingViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    var tanyaBuang by rememberSaveable { mutableStateOf(false) }
    var pilihWaktu by rememberSaveable { mutableStateOf(false) }
    var diizinkan by rememberSaveable { mutableStateOf(context.bolehNotifikasi()) }
    val mintaIzin = rememberLauncherForActivityResult(RequestPermission()) {
        diizinkan = it
        pilihWaktu = true // Diizinkan atau tidak, tenggatnya tetap bisa dipilih.
    }

    // Diperiksa lagi setiap kali layar tampil, termasuk sepulang dari Pengaturan.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { diizinkan = context.bolehNotifikasi() }

    if (viewModel.tutup) {
        LaunchedEffect(Unit) { saatKembali() }
    }

    val kembali = { if (viewModel.berubah) tanyaBuang = true else saatKembali() }
    BackHandler(enabled = viewModel.berubah && !viewModel.tutup) { tanyaBuang = true }

    IsiSunting(
        baru = viewModel.baru,
        siap = viewModel.siap,
        isian = viewModel.isian,
        kesalahan = viewModel.kesalahan,
        diizinkan = diizinkan,
        saatUbah = viewModel::ubahIsian,
        saatPilihWaktu = {
            if (!diizinkan && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                mintaIzin.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                pilihWaktu = true
            }
        },
        saatBukaPengaturan = context::bukaPengaturanAplikasi,
        saatSimpan = viewModel::simpan,
        saatHapus = { saatHapus(viewModel.tugasAsli()) },
        saatKembali = kembali
    )

    if (pilihWaktu) {
        PemilihWaktu(
            awal = viewModel.isian.tenggat,
            saatDipilih = { waktu ->
                viewModel.ubahIsian(viewModel.isian.copy(tenggat = waktu))
                pilihWaktu = false
            },
            saatBatal = { pilihWaktu = false }
        )
    }

    if (tanyaBuang) {
        AlertDialog(
            onDismissRequest = { tanyaBuang = false },
            title = { Text(text = "Buang perubahan?") },
            text = { Text(text = "Yang sudah kamu ubah belum disimpan.") },
            confirmButton = { TextButton(onClick = saatKembali) { Text(text = "Buang") } },
            dismissButton = {
                TextButton(onClick = { tanyaBuang = false }) { Text(text = "Lanjut mengubah") }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IsiSunting(
    baru: Boolean,
    siap: Boolean,
    isian: IsianTugas,
    kesalahan: String?,
    diizinkan: Boolean,
    saatUbah: (IsianTugas) -> Unit,
    saatPilihWaktu: () -> Unit,
    saatBukaPengaturan: () -> Unit,
    saatSimpan: () -> Unit,
    saatHapus: () -> Unit,
    saatKembali: () -> Unit
) {
    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing, // termasuk keyboard
        topBar = {
            TopAppBar(
                title = { Text(text = if (baru) "Tugas baru" else "Ubah tugas") },
                navigationIcon = {
                    IconButton(onClick = saatKembali) {
                        Icon(
                            painter = painterResource(R.drawable.ic_kembali),
                            contentDescription = "Kembali"
                        )
                    }
                },
                actions = {
                    if (!baru) {
                        IconButton(onClick = saatHapus, enabled = siap) {
                            Icon(
                                painter = painterResource(R.drawable.ic_sampah),
                                contentDescription = "Hapus tugas"
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = isian.judul,
                onValueChange = { saatUbah(isian.copy(judul = it)) },
                label = { Text(text = "Judul") },
                enabled = siap,
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences
                ),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = isian.catatan,
                onValueChange = { saatUbah(isian.copy(catatan = it)) },
                label = { Text(text = "Catatan") },
                enabled = siap,
                minLines = 2,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences
                ),
                modifier = Modifier.fillMaxWidth()
            )
            BagianPengingat(
                tenggat = isian.tenggat,
                aktif = siap,
                diizinkan = diizinkan,
                saatPilih = saatPilihWaktu,
                saatHapus = { saatUbah(isian.copy(tenggat = null)) },
                saatBukaPengaturan = saatBukaPengaturan
            )
            if (kesalahan != null) {
                Text(text = kesalahan, color = MaterialTheme.colorScheme.error)
            }
            Button(
                onClick = saatSimpan,
                enabled = siap,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "Simpan")
            }
        }
    }
}

@Composable
private fun BagianPengingat(
    tenggat: Long?,
    aktif: Boolean,
    diizinkan: Boolean,
    saatPilih: () -> Unit,
    saatHapus: () -> Unit,
    saatBukaPengaturan: () -> Unit
) {
    Column {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = saatPilih,
                enabled = aktif,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = if (tenggat == null) {
                        "Ingatkan saya"
                    } else {
                        labelWaktu(tenggat, System.currentTimeMillis())
                    }
                )
            }
            if (tenggat != null) {
                TextButton(onClick = saatHapus, enabled = aktif) { Text(text = "Hapus") }
            }
        }
        if (tenggat != null && !diizinkan) {
            Text(
                text = "Notifikasi belum diizinkan, jadi pengingatnya tidak akan tampil.",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
            TextButton(onClick = saatBukaPengaturan) { Text(text = "Buka Pengaturan") }
        }
    }
}

@Composable
private fun Contoh(
    baru: Boolean,
    isian: IsianTugas,
    kesalahan: String? = null,
    diizinkan: Boolean = true
) {
    DaftarTugasTheme(dynamicColor = false) {
        IsiSunting(
            baru = baru,
            siap = true,
            isian = isian,
            kesalahan = kesalahan,
            diizinkan = diizinkan,
            saatUbah = {},
            saatPilihWaktu = {},
            saatBukaPengaturan = {},
            saatSimpan = {},
            saatHapus = {},
            saatKembali = {}
        )
    }
}

@Preview(name = "Baru", widthDp = 360, heightDp = 720)
@Composable
private fun BaruPreview() =
    Contoh(baru = true, isian = IsianTugas(), kesalahan = "Tulis judul tugasnya dulu.")

@Preview(name = "Tanpa izin", widthDp = 360, heightDp = 720)
@Composable
private fun TanpaIzinPreview() = Contoh(
    baru = false,
    isian = IsianTugas("Servis motor", "Ganti oli", 1_798_434_000_000),
    diizinkan = false
)
