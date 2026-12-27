package id.belajarandroid.bukutamu

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import id.belajarandroid.bukutamu.ui.theme.BukuTamuTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LayarKoneksi(idProyek: String, keadaan: KeadaanKoneksi, saatPeriksa: () -> Unit) {
    Scaffold(
        topBar = { TopAppBar(title = { Text(text = "Buku Tamu") }) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = "Proyek Firebase", style = MaterialTheme.typography.labelLarge)
                    Text(text = idProyek, style = MaterialTheme.typography.titleLarge)
                    Text(text = tulisKeadaan(keadaan))
                    if (keadaan == KeadaanKoneksi.MEMERIKSA) {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }
                }
            }
            Button(
                onClick = saatPeriksa,
                enabled = keadaan != KeadaanKoneksi.MEMERIKSA
            ) {
                Text(text = "Periksa koneksi")
            }
        }
    }
}

private fun tulisKeadaan(keadaan: KeadaanKoneksi): String = when (keadaan) {
    KeadaanKoneksi.BELUM_DIPERIKSA -> "Belum diperiksa"
    KeadaanKoneksi.MEMERIKSA -> "Menghubungi Firebase…"
    KeadaanKoneksi.TERHUBUNG -> "Terhubung ke Firebase"
    KeadaanKoneksi.GAGAL -> "Tidak bisa terhubung. Periksa internet, lalu coba lagi."
}

@Composable
private fun Contoh(keadaan: KeadaanKoneksi) {
    BukuTamuTheme(dynamicColor = false) {
        LayarKoneksi(idProyek = "belajar-android-1234", keadaan = keadaan, saatPeriksa = {})
    }
}

@Preview(name = "Belum diperiksa", widthDp = 360, heightDp = 320)
@Composable
private fun BelumPreview() = Contoh(KeadaanKoneksi.BELUM_DIPERIKSA)

@Preview(name = "Memeriksa", widthDp = 360, heightDp = 320)
@Composable
private fun MemeriksaPreview() = Contoh(KeadaanKoneksi.MEMERIKSA)

@Preview(name = "Terhubung", widthDp = 360, heightDp = 320)
@Composable
private fun TerhubungPreview() = Contoh(KeadaanKoneksi.TERHUBUNG)

@Preview(name = "Gagal", widthDp = 360, heightDp = 320)
@Composable
private fun GagalPreview() = Contoh(KeadaanKoneksi.GAGAL)
