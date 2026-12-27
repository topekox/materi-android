package id.belajarandroid.bukutamu

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import id.belajarandroid.bukutamu.ui.theme.BukuTamuTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LayarPesan(
    pengguna: Pengguna,
    keadaan: KeadaanPesan,
    tersambung: Boolean,
    tulisan: String,
    info: String?,
    pengumumanAktif: Boolean,
    saatUbahTulisan: (String) -> Unit,
    saatKirim: () -> Unit,
    saatHapus: (Pesan) -> Unit,
    saatCobaLagi: () -> Unit,
    saatInfoTampil: () -> Unit,
    saatUbahPengumuman: () -> Unit,
    saatKeluar: () -> Unit
) {
    val snackbar = remember { SnackbarHostState() }
    var akanDihapus by remember { mutableStateOf<Pesan?>(null) }

    LaunchedEffect(info) {
        if (info != null) {
            snackbar.showSnackbar(info)
            saatInfoTampil()
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = { Text(text = "Buku Tamu") },
                actions = {
                    TombolPengumuman(aktif = pengumumanAktif, saatKlik = saatUbahPengumuman)
                    TextButton(onClick = saatKeluar) { Text(text = "Keluar") }
                }
            )
        },
        bottomBar = {
            KolomTulis(
                tulisan = tulisan,
                aktif = tersambung && keadaan is KeadaanPesan.Ada,
                saatBerubah = saatUbahTulisan,
                saatKirim = saatKirim
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbar) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (!tersambung) {
                Text(
                    text = "Tidak tersambung. Pesan baru belum bisa dikirim.",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
            when (keadaan) {
                KeadaanPesan.Memuat -> DiTengah { CircularProgressIndicator() }
                KeadaanPesan.Gagal -> DiTengah {
                    Text(text = "Pesan tidak bisa dibaca.")
                    Button(onClick = saatCobaLagi) { Text(text = "Coba lagi") }
                }
                is KeadaanPesan.Ada -> if (keadaan.daftar.isEmpty()) {
                    DiTengah { Text(text = "Belum ada pesan. Tulis yang pertama!") }
                } else {
                    DaftarPesan(
                        daftar = keadaan.daftar,
                        uidSaya = pengguna.id,
                        saatHapus = { akanDihapus = it }
                    )
                }
            }
        }
    }

    akanDihapus?.let { pesan ->
        AlertDialog(
            onDismissRequest = { akanDihapus = null },
            title = { Text(text = "Hapus pesan ini?") },
            text = { Text(text = "Pesannya hilang untuk semua orang.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        saatHapus(pesan)
                        akanDihapus = null
                    }
                ) { Text(text = "Hapus") }
            },
            dismissButton = {
                TextButton(onClick = { akanDihapus = null }) { Text(text = "Batal") }
            }
        )
    }
}

@Composable
private fun TombolPengumuman(aktif: Boolean, saatKlik: () -> Unit) {
    IconButton(onClick = saatKlik) {
        Icon(
            painter = painterResource(
                if (aktif) R.drawable.ic_lonceng else R.drawable.ic_lonceng_mati
            ),
            contentDescription = if (aktif) "Matikan pengumuman" else "Nyalakan pengumuman"
        )
    }
}

@Composable
private fun DaftarPesan(daftar: List<Pesan>, uidSaya: String, saatHapus: (Pesan) -> Unit) {
    val posisi = rememberLazyListState()
    val terbaru = daftar.last()

    // Ikut turun kalau pesannya milik sendiri, atau kalau memang sedang di bawah.
    LaunchedEffect(terbaru.id) {
        if (terbaru.uid == uidSaya || posisi.firstVisibleItemIndex <= 1) {
            posisi.animateScrollToItem(0)
        }
    }

    // Dibalik supaya pesan terbaru ada di bawah, dekat kolom tulis.
    LazyColumn(
        state = posisi,
        reverseLayout = true,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.Bottom),
        modifier = Modifier.fillMaxSize()
    ) {
        items(items = daftar.asReversed(), key = { it.id }) { pesan ->
            KartuPesan(
                pesan = pesan,
                milikSaya = pesan.uid == uidSaya,
                saatHapus = { saatHapus(pesan) }
            )
        }
    }
}

@Composable
private fun KartuPesan(pesan: Pesan, milikSaya: Boolean, saatHapus: () -> Unit) {
    val warna = if (milikSaya) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceContainerHighest
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = warna),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(start = 16.dp)) {
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .weight(1f)
                    .padding(top = 12.dp, end = 16.dp, bottom = 12.dp)
            ) {
                Text(
                    text = "${pesan.nama} · ${jam(pesan.waktu)}",
                    style = MaterialTheme.typography.labelMedium
                )
                Text(text = pesan.isi)
            }
            if (milikSaya) {
                IconButton(onClick = saatHapus) {
                    Icon(
                        painter = painterResource(R.drawable.ic_hapus),
                        contentDescription = "Hapus pesan: ${pesan.isi}"
                    )
                }
            }
        }
    }
}

@Composable
private fun KolomTulis(
    tulisan: String,
    aktif: Boolean,
    saatBerubah: (String) -> Unit,
    saatKirim: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .windowInsetsPadding(
                WindowInsets.safeDrawing.only(
                    WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal
                )
            )
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        OutlinedTextField(
            value = tulisan,
            onValueChange = saatBerubah,
            placeholder = { Text(text = "Tulis pesan") },
            maxLines = 4,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences
            ),
            modifier = Modifier.weight(1f)
        )
        IconButton(onClick = saatKirim, enabled = aktif && tulisan.isNotBlank()) {
            Icon(
                painter = painterResource(R.drawable.ic_kirim),
                contentDescription = "Kirim"
            )
        }
    }
}

@Composable
private fun DiTengah(isi: @Composable () -> Unit) {
    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            isi()
        }
    }
}

private fun jam(waktu: Long): String =
    SimpleDateFormat("d MMM, HH.mm", Locale.forLanguageTag("id")).format(Date(waktu))

private val ani = Pengguna(id = "1", nama = "Ani", email = "ani@example.com")

private val contohDaftar = listOf(
    Pesan("a", "2", "Budi", "Halo, salam kenal dari Bandung!", 1_798_340_400_000),
    Pesan("b", "1", "Ani", "Selamat datang, Budi.", 1_798_340_520_000)
)

@Composable
private fun Contoh(
    keadaan: KeadaanPesan,
    tersambung: Boolean = true,
    pengumumanAktif: Boolean = false
) {
    BukuTamuTheme(dynamicColor = false) {
        LayarPesan(
            pengguna = ani,
            keadaan = keadaan,
            tersambung = tersambung,
            tulisan = "",
            info = null,
            pengumumanAktif = pengumumanAktif,
            saatUbahTulisan = {},
            saatKirim = {},
            saatHapus = {},
            saatCobaLagi = {},
            saatInfoTampil = {},
            saatUbahPengumuman = {},
            saatKeluar = {}
        )
    }
}

@Preview(name = "Ada pesan", widthDp = 360, heightDp = 640)
@Composable
private fun AdaPreview() = Contoh(KeadaanPesan.Ada(contohDaftar))

@Preview(name = "Pengumuman aktif", widthDp = 360, heightDp = 640)
@Composable
private fun AktifPreview() = Contoh(KeadaanPesan.Ada(contohDaftar), pengumumanAktif = true)

@Preview(name = "Kosong", widthDp = 360, heightDp = 640)
@Composable
private fun KosongPreview() = Contoh(KeadaanPesan.Ada(emptyList()))

@Preview(name = "Terputus", widthDp = 360, heightDp = 640)
@Composable
private fun TerputusPreview() = Contoh(KeadaanPesan.Ada(contohDaftar), tersambung = false)

@Preview(name = "Gagal", widthDp = 360, heightDp = 640)
@Composable
private fun GagalPreview() = Contoh(KeadaanPesan.Gagal)
