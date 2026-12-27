package id.belajarandroid.album

import android.content.ActivityNotFoundException
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickMultipleVisualMedia
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.activity.result.contract.ActivityResultContracts.TakePicture
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import id.belajarandroid.album.ui.theme.AlbumFotoTheme

private const val PILIHAN_TERBANYAK = 10

@Composable
fun LayarAlbum(viewModel: AlbumViewModel, saatBuka: (Foto) -> Unit) {
    val context = LocalContext.current
    val semua by viewModel.semua.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }

    val galeri = rememberLauncherForActivityResult(
        PickMultipleVisualMedia(PILIHAN_TERBANYAK)
    ) { alamat ->
        viewModel.tambah(alamat.map { it.toString() })
    }
    val kamera = rememberLauncherForActivityResult(TakePicture()) { berhasil ->
        val hasil = context.berkasKamera()
        if (berhasil) {
            viewModel.tambah(listOf(hasil.toUri().toString())) { hasil.delete() }
        }
    }

    IsiAlbum(
        semua = semua,
        hanyaFavorit = viewModel.hanyaFavorit,
        kemajuan = viewModel.kemajuan,
        snackbar = snackbar,
        saatSaring = viewModel::saring,
        saatGaleri = { galeri.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly)) },
        saatKamera = {
            try {
                kamera.launch(context.alamatBersama(context.berkasKamera()))
            } catch (_: ActivityNotFoundException) {
                Toast.makeText(context, "Tidak ada aplikasi kamera", Toast.LENGTH_SHORT).show()
            }
        },
        saatBuka = saatBuka
    )

    viewModel.info?.let { info ->
        LaunchedEffect(info) {
            when (info) {
                is Info.GagalDitambah -> {
                    snackbar.showSnackbar("${info.jumlah} foto tidak bisa ditambahkan")
                    viewModel.infoSudahTampil()
                }
                is Info.Terhapus -> {
                    val hasil = snackbar.showSnackbar(
                        message = "Foto dihapus",
                        actionLabel = "Urungkan",
                        duration = SnackbarDuration.Long
                    )
                    if (hasil == SnackbarResult.ActionPerformed) {
                        viewModel.urungkanHapus(info.foto)
                    } else {
                        viewModel.infoSudahTampil()
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IsiAlbum(
    semua: List<Foto>?,
    hanyaFavorit: Boolean,
    kemajuan: Kemajuan?,
    snackbar: SnackbarHostState,
    saatSaring: (Boolean) -> Unit,
    saatGaleri: () -> Unit,
    saatKamera: () -> Unit,
    saatBuka: (Foto) -> Unit
) {
    val tampil = semua?.filter { it.favorit || !hanyaFavorit }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = { TopAppBar(title = { Text(text = "Album Foto") }) },
        snackbarHost = { SnackbarHost(hostState = snackbar) },
        floatingActionButton = {
            // Satu per satu: tombolnya disembunyikan selama foto masih disalin.
            if (kemajuan == null) {
                TombolTambah(saatGaleri = saatGaleri, saatKamera = saatKamera)
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (kemajuan != null) BarisKemajuan(kemajuan)
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                FilterChip(
                    selected = !hanyaFavorit,
                    onClick = { saatSaring(false) },
                    label = { Text(text = "Semua") }
                )
                FilterChip(
                    selected = hanyaFavorit,
                    onClick = { saatSaring(true) },
                    label = { Text(text = "Favorit") }
                )
            }
            if (tampil?.isEmpty() == true) {
                Text(
                    text = if (semua.isEmpty()) {
                        "Belum ada foto. Ketuk + untuk menambah."
                    } else {
                        "Belum ada foto favorit."
                    },
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp)
                )
            }
            // Jumlah kolom menyesuaikan lebar layar.
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 110.dp),
                contentPadding = PaddingValues(
                    start = 4.dp,
                    end = 4.dp,
                    top = 4.dp,
                    bottom = 88.dp // Supaya foto terakhir tidak tertutup tombol +.
                ),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(items = tampil.orEmpty(), key = { it.id }) { foto ->
                    KotakFoto(
                        foto = foto,
                        saatBuka = { saatBuka(foto) },
                        modifier = Modifier.animateItem()
                    )
                }
            }
        }
    }
}

@Composable
private fun BarisKemajuan(kemajuan: Kemajuan) {
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Text(text = "Menyalin foto ${kemajuan.selesai} dari ${kemajuan.jumlah}")
        LinearProgressIndicator(
            progress = { kemajuan.selesai.toFloat() / kemajuan.jumlah },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        )
    }
}

@Composable
private fun TombolTambah(saatGaleri: () -> Unit, saatKamera: () -> Unit) {
    var terbuka by remember { mutableStateOf(false) }

    Box {
        FloatingActionButton(onClick = { terbuka = true }) {
            Icon(
                painter = painterResource(R.drawable.ic_tambah),
                contentDescription = "Tambah foto"
            )
        }
        DropdownMenu(expanded = terbuka, onDismissRequest = { terbuka = false }) {
            DropdownMenuItem(
                text = { Text(text = "Pilih dari galeri") },
                onClick = {
                    terbuka = false
                    saatGaleri()
                }
            )
            DropdownMenuItem(
                text = { Text(text = "Ambil dengan kamera") },
                onClick = {
                    terbuka = false
                    saatKamera()
                }
            )
        }
    }
}

@Composable
private fun KotakFoto(foto: Foto, saatBuka: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .clickable(onClickLabel = "Buka foto", onClick = saatBuka)
    ) {
        AsyncImage(
            model = LocalContext.current.berkasFoto(foto.id),
            contentDescription = foto.deskripsi,
            contentScale = ContentScale.Crop,
            error = painterResource(R.drawable.ic_foto_rusak),
            modifier = Modifier.fillMaxSize()
        )
        if (foto.favorit) {
            Icon(
                painter = painterResource(R.drawable.ic_favorit),
                contentDescription = "Favorit",
                tint = Color.White,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(4.dp)
                    .size(20.dp)
            )
        }
    }
}

val contohFoto = listOf(
    Foto("1", "Gunung di pagi hari", ditambahkan = 5, favorit = true),
    Foto("2", "Pantai", ditambahkan = 4),
    Foto("3", ditambahkan = 3),
    Foto("4", ditambahkan = 2, favorit = true)
)

@Composable
private fun Contoh(semua: List<Foto>, kemajuan: Kemajuan? = null) {
    AlbumFotoTheme(dynamicColor = false) {
        IsiAlbum(
            semua = semua,
            hanyaFavorit = false,
            kemajuan = kemajuan,
            snackbar = remember { SnackbarHostState() },
            saatSaring = {},
            saatGaleri = {},
            saatKamera = {},
            saatBuka = {}
        )
    }
}

@Preview(name = "Menyalin", widthDp = 360, heightDp = 640)
@Composable
private fun MenyalinPreview() = PratinjauGambar { Contoh(contohFoto, Kemajuan(2, 5)) }

@Preview(name = "Kosong", widthDp = 360, heightDp = 640)
@Composable
private fun KosongPreview() = Contoh(emptyList())
