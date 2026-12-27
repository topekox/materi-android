package id.belajarandroid.bukutamu

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import id.belajarandroid.bukutamu.ui.theme.BukuTamuTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LayarBeranda(pengguna: Pengguna, saatKeluar: () -> Unit) {
    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = { Text(text = "Buku Tamu") },
                actions = { TextButton(onClick = saatKeluar) { Text(text = "Keluar") } }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = if (pengguna.nama.isEmpty()) "Halo!" else "Halo, ${pengguna.nama}!",
                style = MaterialTheme.typography.headlineMedium
            )
            Text(text = "Kamu masuk sebagai ${pengguna.email}")
        }
    }
}

@Preview(name = "Beranda", widthDp = 360, heightDp = 480)
@Composable
private fun BerandaPreview() {
    BukuTamuTheme(dynamicColor = false) {
        LayarBeranda(
            pengguna = Pengguna(id = "1", nama = "Ani", email = "ani@example.com"),
            saatKeluar = {}
        )
    }
}
