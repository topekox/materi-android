package id.belajarandroid.pesanan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import id.belajarandroid.pesanan.ui.theme.FormPesananTheme

@Preview(name = "1. Text", showBackground = true, widthDp = 320)
@Composable
private fun TeksPreview() {
    FormPesananTheme {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "headlineMedium", style = MaterialTheme.typography.headlineMedium)
            Text(text = "titleMedium", style = MaterialTheme.typography.titleMedium)
            Text(text = "bodyLarge", style = MaterialTheme.typography.bodyLarge)
            Text(text = "bodySmall", style = MaterialTheme.typography.bodySmall)
            Text(
                text = "Tebal dan berwarna",
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Teks panjang ini dipotong setelah satu baris",
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Preview(name = "2. Tombol", showBackground = true, widthDp = 320)
@Composable
private fun TombolPreview() {
    FormPesananTheme {
        Column(modifier = Modifier.padding(16.dp)) {
            Button(onClick = {}) { Text(text = "Button") }
            FilledTonalButton(onClick = {}) { Text(text = "FilledTonalButton") }
            ElevatedButton(onClick = {}) { Text(text = "ElevatedButton") }
            OutlinedButton(onClick = {}) { Text(text = "OutlinedButton") }
            TextButton(onClick = {}) { Text(text = "TextButton") }
            Button(onClick = {}, enabled = false) { Text(text = "enabled = false") }
            Button(onClick = {}) {
                Icon(
                    painter = painterResource(R.drawable.ic_tambah),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Dengan ikon")
            }
        }
    }
}

@Preview(name = "3. Kolom teks", showBackground = true, widthDp = 320)
@Composable
private fun KolomPreview() {
    FormPesananTheme {
        Column(modifier = Modifier.padding(16.dp)) {
            KolomNama(nama = "", saatBerubah = {}, salah = false)
            KolomNama(nama = "Budi", saatBerubah = {}, salah = false)
            KolomNama(nama = "", saatBerubah = {}, salah = true)
        }
    }
}

@Preview(name = "4. Pilihan", showBackground = true, widthDp = 320)
@Composable
private fun PilihanPreview() {
    FormPesananTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            PilihanUkuran(terpilih = Ukuran.SEDANG, saatDipilih = {})
            BarisCentang("Gula aren", HARGA_GULA_AREN, true, {})
            BarisCentang("Es krim", HARGA_ES_KRIM, false, {})
            BarisSakelar(teks = "Dibungkus", menyala = true, saatBerubah = {})
            PengaturManis(manis = 75f, saatBerubah = {})
            PengaturJumlah(jumlah = 1, saatBerubah = {})
        }
    }
}
