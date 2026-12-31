package id.belajarandroid.absensi

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.belajarandroid.absensi.ui.theme.AbsensiTheme

@Composable
fun LayarBeranda(
    saatAbsen: (Karyawan, Jenis) -> Unit,
    saatAbsenWajah: () -> Unit,
    saatDaftarWajah: (Karyawan) -> Unit,
    saatRiwayat: () -> Unit,
    viewModel: BerandaViewModel = hiltViewModel()
) {
    val tanggal by viewModel.tanggal.collectAsStateWithLifecycle()
    val kehadiran by viewModel.kehadiran.collectAsStateWithLifecycle()

    LifecycleResumeEffect(viewModel) {
        viewModel.perbaruiTanggal()
        onPauseOrDispose { }
    }
    IsiLayarBeranda(
        tanggal = tanggal,
        kehadiran = kehadiran,
        saatAbsen = saatAbsen,
        saatAbsenWajah = saatAbsenWajah,
        saatDaftarWajah = saatDaftarWajah,
        saatHapusWajah = viewModel::hapusWajah,
        saatRiwayat = saatRiwayat,
        saatSimpan = viewModel::simpan,
        saatHapus = viewModel::hapus
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun IsiLayarBeranda(
    tanggal: String,
    kehadiran: List<Kehadiran>?,
    saatAbsen: (Karyawan, Jenis) -> Unit,
    saatAbsenWajah: () -> Unit,
    saatDaftarWajah: (Karyawan) -> Unit,
    saatRiwayat: () -> Unit,
    saatHapusWajah: (Karyawan) -> Unit,
    saatSimpan: (Karyawan) -> Unit,
    saatHapus: (Karyawan) -> Unit
) {
    // null: dialog tertutup, 0: karyawan baru.
    var idDiubah by rememberSaveable { mutableStateOf<Long?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Absensi") },
                actions = { TextButton(onClick = saatRiwayat) { Text(text = "Riwayat") } }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = { idDiubah = 0 }) { Text(text = "Tambah karyawan") }
        }
    ) { batas ->
        Column(modifier = Modifier.padding(batas)) {
            Text(
                text = teksTanggal(tanggal),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            if (kehadiran?.isEmpty() == true) {
                Text(text = "Belum ada karyawan. Tambahkan dulu.", modifier = Modifier.padding(16.dp))
            }
            if (kehadiran.orEmpty().any { it.adaWajah }) {
                Button(
                    onClick = saatAbsenWajah,
                    modifier = Modifier.fillMaxWidth().padding(start = 16.dp, top = 12.dp, end = 16.dp)
                ) {
                    Text(text = "Absen dengan wajah")
                }
            }
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 300.dp),
                contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 96.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(kehadiran.orEmpty(), key = { it.karyawan.id }) {
                    KartuKaryawan(it, saatAbsen, saatDaftarWajah, saatUbah = { idDiubah = it.karyawan.id })
                }
            }
        }
    }

    idDiubah?.let { id ->
        val lama = kehadiran?.find { it.karyawan.id == id }
        DialogKaryawan(
            karyawan = lama?.karyawan ?: Karyawan(nama = ""),
            adaWajah = lama?.adaWajah == true,
            saatHapusWajah = saatHapusWajah,
            saatTutup = { idDiubah = null },
            saatSimpan = {
                saatSimpan(it)
                idDiubah = null
            },
            saatHapus = {
                saatHapus(it)
                idDiubah = null
            }
        )
    }
}

@Composable
private fun KartuKaryawan(
    kehadiran: Kehadiran,
    saatAbsen: (Karyawan, Jenis) -> Unit,
    saatDaftarWajah: (Karyawan) -> Unit,
    saatUbah: () -> Unit
) {
    val karyawan = kehadiran.karyawan

    Card {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = karyawan.nama,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = saatUbah) { Text(text = "Ubah") }
            }
            Text(text = teksKehadiran(kehadiran))
            val berikutnya = kehadiran.berikutnya
            if (berikutnya != null) {
                OutlinedButton(
                    onClick = { saatAbsen(karyawan, berikutnya) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                ) {
                    Text(text = "Pilih nama untuk ${berikutnya.label.lowercase()}")
                }
            }
            if (!kehadiran.adaWajah) {
                TextButton(onClick = { saatDaftarWajah(karyawan) }) { Text(text = "Daftarkan wajah") }
            }
        }
    }
}

fun teksKehadiran(kehadiran: Kehadiran): String = when {
    kehadiran.masuk == null -> "Belum absen"
    kehadiran.pulang == null -> "Masuk ${teksJam(kehadiran.masuk)}"
    else -> "Masuk ${teksJam(kehadiran.masuk)}, pulang ${teksJam(kehadiran.pulang)}"
}

@Composable
private fun DialogKaryawan(
    karyawan: Karyawan,
    adaWajah: Boolean,
    saatHapusWajah: (Karyawan) -> Unit,
    saatTutup: () -> Unit,
    saatSimpan: (Karyawan) -> Unit,
    saatHapus: (Karyawan) -> Unit
) {
    var nama by rememberSaveable { mutableStateOf(karyawan.nama) }
    val baru = karyawan.id == 0L

    AlertDialog(
        onDismissRequest = saatTutup,
        title = { Text(text = if (baru) "Karyawan baru" else "Ubah karyawan") },
        text = {
            Column {
                OutlinedTextField(
                    value = nama,
                    onValueChange = { nama = it.take(50) },
                    label = { Text(text = "Nama") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words)
                )
                if (adaWajah) {
                    TextButton(onClick = { saatHapusWajah(karyawan) }) { Text(text = "Hapus data wajah") }
                }
                if (!baru) {
                    TextButton(onClick = { saatHapus(karyawan) }) {
                        Text(text = "Hapus dari daftar", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { saatSimpan(karyawan.copy(nama = nama.trim())) },
                enabled = nama.isNotBlank()
            ) { Text(text = "Simpan") }
        },
        dismissButton = { TextButton(onClick = saatTutup) { Text(text = "Batal") } }
    )
}

@Preview(widthDp = 360, heightDp = 720)
@Composable
private fun LayarBerandaPreview() {
    AbsensiTheme(dynamicColor = false) {
        IsiLayarBeranda(
            tanggal = "2026-12-28",
            kehadiran = listOf(
                Kehadiran(Karyawan(1, "Ani"), 1_798_416_000_000, 1_798_448_400_000, adaWajah = true),
                Kehadiran(Karyawan(2, "Budi"), 1_798_417_200_000, null, adaWajah = true),
                Kehadiran(Karyawan(3, "Citra"), null, null)
            ),
            saatAbsen = { _, _ -> },
            saatAbsenWajah = {},
            saatDaftarWajah = {},
            saatHapusWajah = {},
            saatRiwayat = {},
            saatSimpan = {},
            saatHapus = {}
        )
    }
}
