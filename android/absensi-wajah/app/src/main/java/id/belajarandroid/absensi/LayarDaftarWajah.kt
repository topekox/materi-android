package id.belajarandroid.absensi

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import id.belajarandroid.absensi.ui.theme.AbsensiTheme

@Composable
fun LayarDaftarWajah(saatKembali: () -> Unit, viewModel: DaftarWajahViewModel = hiltViewModel()) {
    var tanpaKamera by remember { mutableStateOf(false) }

    Scaffold(topBar = { BilahAtas("Daftarkan wajah", saatKembali) }) { batas ->
        Box(modifier = Modifier.fillMaxSize().padding(batas)) {
            val hasil = viewModel.hasil
            when {
                viewModel.disetujui == null -> Persetujuan(viewModel.nama, viewModel::setuju, saatKembali)
                hasil != null -> Pesan(hasil, "Selesai", saatKembali)
                tanpaKamera -> Pesan("Kamera depan tidak bisa dibuka.", "Kembali", saatKembali)
                else -> DenganIzinKamera {
                    BingkaiWajah(viewModel.petunjuk) {
                        KameraWajah(
                            saatGambar = viewModel::saatGambar,
                            saatGagal = { tanpaKamera = true },
                            ambilCiri = viewModel::ambilCiri,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Persetujuan(nama: String, saatSetuju: () -> Unit, saatTolak: () -> Unit) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp)
    ) {
        Text(text = "Persetujuan $nama", style = MaterialTheme.typography.headlineSmall)
        Text(text = "Bacalah sendiri sebelum menyetujui.")
        Text(text = "• Wajahmu diubah menjadi 128 angka untuk mengenalimu saat absen.")
        Text(text = "• Angka itu disimpan terenkripsi di HP ini. Fotonya tidak disimpan, dan tidak ada yang dikirim ke internet.")
        Text(text = "• Kamu bisa menghapusnya kapan saja lewat Ubah, lalu Hapus data wajah.")
        Text(text = "• Kalau tidak setuju, kamu tetap bisa absen dengan memilih nama.")
        Button(onClick = saatSetuju, modifier = Modifier.fillMaxWidth()) { Text(text = "Saya $nama dan setuju") }
        OutlinedButton(onClick = saatTolak, modifier = Modifier.fillMaxWidth()) { Text(text = "Tidak setuju") }
    }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun PersetujuanPreview() {
    AbsensiTheme(dynamicColor = false) {
        Persetujuan("Ani", {}, {})
    }
}
