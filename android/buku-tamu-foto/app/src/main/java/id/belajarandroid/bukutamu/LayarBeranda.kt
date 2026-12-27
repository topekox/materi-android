package id.belajarandroid.bukutamu

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import id.belajarandroid.bukutamu.ui.theme.BukuTamuTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LayarBeranda(
    pengguna: Pengguna,
    keadaan: KeadaanFoto,
    saatPilihFoto: () -> Unit,
    saatHapusFoto: () -> Unit,
    saatKeluar: () -> Unit
) {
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
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FotoProfil(nama = pengguna.nama, keadaan = keadaan)
            Text(
                text = if (pengguna.nama.isEmpty()) "Halo!" else "Halo, ${pengguna.nama}!",
                style = MaterialTheme.typography.headlineMedium
            )
            Text(text = "Kamu masuk sebagai ${pengguna.email}")
            keadaan.pesan?.let { Text(text = it, color = MaterialTheme.colorScheme.error) }
            Button(onClick = saatPilihFoto, enabled = !keadaan.sedangProses) {
                Text(text = if (keadaan.foto == null) "Pilih foto" else "Ganti foto")
            }
            if (keadaan.foto != null) {
                TextButton(onClick = saatHapusFoto, enabled = !keadaan.sedangProses) {
                    Text(text = "Hapus foto")
                }
            }
        }
    }
}

@Composable
private fun FotoProfil(nama: String, keadaan: KeadaanFoto) {
    // Dibaca ulang hanya kalau fotonya berganti.
    val gambar = remember(keadaan.foto) {
        keadaan.foto?.data?.let { BitmapFactory.decodeByteArray(it, 0, it.size) }?.asImageBitmap()
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(160.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer)
    ) {
        if (gambar != null) {
            Image(
                bitmap = gambar,
                contentDescription = "Foto profil",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                text = nama.take(1).uppercase(),
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
        if (keadaan.sedangProses) CircularProgressIndicator()
    }
}

@Composable
private fun Contoh(keadaan: KeadaanFoto) {
    BukuTamuTheme(dynamicColor = false) {
        LayarBeranda(
            pengguna = Pengguna(id = "1", nama = "Ani", email = "ani@example.com"),
            keadaan = keadaan,
            saatPilihFoto = {},
            saatHapusFoto = {},
            saatKeluar = {}
        )
    }
}

@Preview(name = "Belum ada foto", widthDp = 360, heightDp = 480)
@Composable
private fun KosongPreview() = Contoh(KeadaanFoto())

@Preview(name = "Proses", widthDp = 360, heightDp = 480)
@Composable
private fun ProsesPreview() = Contoh(KeadaanFoto(sedangProses = true))

@Preview(name = "Gagal", widthDp = 360, heightDp = 480)
@Composable
private fun GagalPreview() = Contoh(KeadaanFoto(pesan = "Foto gagal diunggah."))
