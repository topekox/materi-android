package id.belajarandroid.absensi

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun LayarRiwayat(saatKembali: () -> Unit, viewModel: RiwayatViewModel = hiltViewModel()) {
    val tanggal by viewModel.tanggal.collectAsStateWithLifecycle()
    val kehadiran by viewModel.kehadiran.collectAsStateWithLifecycle()

    Scaffold(topBar = { BilahAtas("Riwayat", saatKembali) }) { batas ->
        Column(modifier = Modifier.padding(batas)) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                TextButton(onClick = { viewModel.geser(-1) }) { Text(text = "Sebelum") }
                Text(
                    text = teksTanggal(tanggal),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = { viewModel.geser(1) }, enabled = tanggal < viewModel.hariIni) {
                    Text(text = "Sesudah")
                }
            }
            if (kehadiran?.isEmpty() == true) {
                Text(text = "Tidak ada absen di tanggal ini.", modifier = Modifier.padding(16.dp))
            }
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(kehadiran.orEmpty(), key = { it.karyawan.id }) {
                    ListItem(
                        headlineContent = { Text(text = it.karyawan.nama) },
                        supportingContent = { Text(text = teksRiwayat(it)) }
                    )
                }
            }
        }
    }
}

/** Seperti di halaman awal, ditambah cara absennya. */
private fun teksRiwayat(kehadiran: Kehadiran): String = listOfNotNull(
    kehadiran.masuk?.let { "Masuk ${teksJam(it)} (${kehadiran.caraMasuk?.label})" },
    // Absen pulang dari versi 1 belum punya keterangan cara.
    kehadiran.pulang?.let { "pulang ${teksJam(it)} (${(kehadiran.caraPulang ?: Cara.NAMA).label})" }
).joinToString()

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BilahAtas(judul: String, saatKembali: () -> Unit) {
    TopAppBar(
        title = { Text(text = judul) },
        navigationIcon = {
            IconButton(onClick = saatKembali) {
                Icon(painterResource(R.drawable.ic_kembali), contentDescription = "Kembali")
            }
        }
    )
}
