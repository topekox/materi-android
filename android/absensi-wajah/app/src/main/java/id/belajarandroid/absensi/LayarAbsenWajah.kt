package id.belajarandroid.absensi

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import id.belajarandroid.absensi.ui.theme.AbsensiTheme

@Composable
fun LayarAbsenWajah(saatKembali: () -> Unit, viewModel: AbsenWajahViewModel = hiltViewModel()) {
    var tanpaKamera by remember { mutableStateOf(false) }

    Scaffold(topBar = { BilahAtas("Absen dengan wajah", saatKembali) }) { batas ->
        Box(modifier = Modifier.fillMaxSize().padding(batas)) {
            val hasil = viewModel.hasil
            when {
                hasil != null -> IsiHasil(hasil, viewModel::catat, viewModel::cobaLagi, saatKembali)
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
private fun IsiHasil(
    hasil: HasilWajah,
    saatCatat: (Kehadiran) -> Unit,
    saatCobaLagi: () -> Unit,
    saatKembali: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(32.dp)
    ) {
        when (hasil) {
            is HasilWajah.Dikenali -> {
                val berikutnya = hasil.kehadiran.berikutnya
                Judul("Apakah kamu ${hasil.kehadiran.karyawan.nama}?")
                if (berikutnya == null) {
                    Text(text = "Absen hari ini sudah lengkap.")
                } else {
                    Button(onClick = { saatCatat(hasil.kehadiran) }) {
                        Text(text = "Ya, absen ${berikutnya.label.lowercase()}")
                    }
                }
                OutlinedButton(onClick = saatCobaLagi) { Text(text = "Bukan saya") }
                OutlinedButton(onClick = saatKembali) { Text(text = "Kembali") }
            }
            HasilWajah.TidakDikenali -> {
                Judul("Tidak dikenali")
                Text(
                    text = "Coba lagi di tempat yang lebih terang, atau absen dengan memilih nama.",
                    textAlign = TextAlign.Center
                )
                Button(onClick = saatCobaLagi) { Text(text = "Coba lagi") }
                OutlinedButton(onClick = saatKembali) { Text(text = "Pilih nama") }
            }
            is HasilWajah.Tercatat -> {
                Judul(hasil.pesan)
                Button(onClick = saatKembali) { Text(text = "Selesai") }
            }
        }
    }
}

@Composable
private fun Judul(teks: String) {
    Text(text = teks, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
}

@Preview(widthDp = 360, heightDp = 340)
@Composable
private fun DikenaliPreview() {
    AbsensiTheme(dynamicColor = false) {
        IsiHasil(HasilWajah.Dikenali(Kehadiran(Karyawan(1, "Ani"), null, null)), {}, {}, {})
    }
}

@Preview(widthDp = 360, heightDp = 340)
@Composable
private fun TidakDikenaliPreview() {
    AbsensiTheme(dynamicColor = false) {
        IsiHasil(HasilWajah.TidakDikenali, {}, {}, {})
    }
}
