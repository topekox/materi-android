package id.belajarandroid.album

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import id.belajarandroid.album.ui.theme.AlbumFotoTheme

@Composable
fun LayarLihat(
    idAwal: String,
    viewModel: AlbumViewModel,
    saatKembali: () -> Unit,
    saatHapus: (Foto) -> Unit
) {
    val context = LocalContext.current
    val semua by viewModel.semua.collectAsStateWithLifecycle()
    // Pager butuh jumlah halaman yang benar sejak awal, jadi tunggu datanya.
    val daftar = semua?.takeIf { it.isNotEmpty() } ?: return

    IsiLihat(
        daftar = daftar,
        idAwal = idAwal,
        saatKembali = saatKembali,
        saatFavorit = viewModel::ubahFavorit,
        saatKeterangan = viewModel::ubahKeterangan,
        saatBagikan = context::bagikan,
        saatHapus = saatHapus
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IsiLihat(
    daftar: List<Foto>,
    idAwal: String,
    saatKembali: () -> Unit,
    saatFavorit: (Foto) -> Unit,
    saatKeterangan: (Foto, String) -> Unit,
    saatBagikan: (Foto) -> Unit,
    saatHapus: (Foto) -> Unit
) {
    val halaman = rememberPagerState(
        initialPage = daftar.indexOfFirst { it.id == idAwal }.coerceAtLeast(0)
    ) { daftar.size }
    val foto = daftar[halaman.currentPage.coerceIn(daftar.indices)]
    var sedangMengubah by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = { Text(text = "${halaman.currentPage + 1} dari ${daftar.size}") },
                navigationIcon = {
                    TombolIkon(R.drawable.ic_kembali, "Kembali", saatKembali)
                },
                actions = {
                    TombolIkon(
                        ikon = if (foto.favorit) {
                            R.drawable.ic_favorit
                        } else {
                            R.drawable.ic_favorit_garis
                        },
                        nama = if (foto.favorit) "Hapus dari favorit" else "Jadikan favorit",
                        saatKlik = { saatFavorit(foto) }
                    )
                    TombolIkon(R.drawable.ic_ubah, "Ubah keterangan") { sedangMengubah = true }
                    TombolIkon(R.drawable.ic_bagikan, "Bagikan") { saatBagikan(foto) }
                    TombolIkon(R.drawable.ic_sampah, "Hapus foto") { saatHapus(foto) }
                }
            )
        }
    ) { innerPadding ->
        HorizontalPager(
            state = halaman,
            key = { daftar[it].id },
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) { nomor ->
            HalamanFoto(foto = daftar[nomor])
        }
    }

    if (sedangMengubah) {
        DialogKeterangan(
            awal = foto.keterangan,
            saatSimpan = { keterangan ->
                saatKeterangan(foto, keterangan)
                sedangMengubah = false
            },
            saatBatal = { sedangMengubah = false }
        )
    }
}

@Composable
private fun HalamanFoto(foto: Foto) {
    Column(modifier = Modifier.fillMaxSize()) {
        AsyncImage(
            model = LocalContext.current.berkasFoto(foto.id),
            contentDescription = foto.deskripsi,
            contentScale = ContentScale.Fit,
            error = painterResource(R.drawable.ic_foto_rusak),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        )
        if (foto.keterangan.isNotBlank()) {
            Text(
                text = foto.keterangan,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            )
        }
    }
}

@Composable
private fun TombolIkon(ikon: Int, nama: String, saatKlik: () -> Unit) {
    IconButton(onClick = saatKlik) {
        Icon(painter = painterResource(ikon), contentDescription = nama)
    }
}

@Composable
private fun DialogKeterangan(awal: String, saatSimpan: (String) -> Unit, saatBatal: () -> Unit) {
    var isi by rememberSaveable { mutableStateOf(awal) }

    AlertDialog(
        onDismissRequest = saatBatal,
        title = { Text(text = "Keterangan foto") },
        text = {
            OutlinedTextField(
                value = isi,
                onValueChange = { isi = it },
                label = { Text(text = "Keterangan") },
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences
                )
            )
        },
        confirmButton = { TextButton(onClick = { saatSimpan(isi) }) { Text(text = "Simpan") } },
        dismissButton = { TextButton(onClick = saatBatal) { Text(text = "Batal") } }
    )
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun LihatPreview() {
    AlbumFotoTheme(dynamicColor = false) {
        PratinjauGambar {
            IsiLihat(
                daftar = contohFoto,
                idAwal = "1",
                saatKembali = {},
                saatFavorit = {},
                saatKeterangan = { _, _ -> },
                saatBagikan = {},
                saatHapus = {}
            )
        }
    }
}
