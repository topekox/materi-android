package id.belajarandroid.cuaca

import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.window.core.layout.WindowSizeClass
import id.belajarandroid.cuaca.ui.theme.CuacaKotaTheme

@Composable
fun LayarCuaca(
    keadaan: KeadaanCuaca,
    fahrenheit: Boolean,
    saatBukaTema: () -> Unit,
    saatSegarkan: () -> Unit,
    saatPesanSelesai: () -> Unit
) {
    val ukuran = currentWindowAdaptiveInfo().windowSizeClass
    val duaPanel = ukuran.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND)

    KerangkaCuaca(
        keadaan = keadaan,
        duaPanel = duaPanel,
        fahrenheit = fahrenheit,
        saatBukaTema = saatBukaTema,
        saatSegarkan = saatSegarkan,
        saatPesanSelesai = saatPesanSelesai
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KerangkaCuaca(
    keadaan: KeadaanCuaca,
    duaPanel: Boolean,
    fahrenheit: Boolean,
    saatBukaTema: () -> Unit,
    saatSegarkan: () -> Unit,
    saatPesanSelesai: () -> Unit
) {
    var idTerpilih by rememberSaveable { mutableStateOf<Int?>(null) }
    val berhasil = keadaan as? KeadaanCuaca.Berhasil
    val terpilih = berhasil?.daftar?.find { it.id == idTerpilih }
    val hanyaDetail = !duaPanel && terpilih != null

    BackHandler(enabled = hanyaDetail) { idTerpilih = null }

    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(berhasil?.pesan) {
        val pesan = berhasil?.pesan ?: return@LaunchedEffect
        val hasil = snackbar.showSnackbar(
            message = pesan,
            actionLabel = "Coba lagi",
            duration = SnackbarDuration.Long
        )
        saatPesanSelesai()
        if (hasil == SnackbarResult.ActionPerformed) saatSegarkan()
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = {
            SnackbarHost(
                hostState = snackbar,
                modifier = Modifier.windowInsetsPadding(
                    WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal)
                )
            )
        },
        topBar = {
            TopAppBar(
                windowInsets = WindowInsets.safeDrawing.only(
                    WindowInsetsSides.Horizontal + WindowInsetsSides.Top
                ),
                title = { Text(text = if (hanyaDetail) terpilih.kota else "Cuaca Kota") },
                navigationIcon = {
                    if (hanyaDetail) {
                        IconButton(onClick = { idTerpilih = null }) {
                            Icon(
                                painter = painterResource(R.drawable.ic_kembali),
                                contentDescription = "Kembali"
                            )
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = saatSegarkan,
                        enabled = berhasil?.menyegarkan == false
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_segarkan),
                            contentDescription = "Segarkan"
                        )
                    }
                    IconButton(onClick = saatBukaTema) {
                        Icon(
                            painter = painterResource(R.drawable.ic_tema),
                            contentDescription = "Tampilan"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        val isi = Modifier
            .fillMaxSize()
            .padding(innerPadding)

        when (keadaan) {
            KeadaanCuaca.Memuat -> LayarMemuat(modifier = isi)

            is KeadaanCuaca.Gagal -> LayarGagal(
                pesan = keadaan.masalah.pesan,
                saatCobaLagi = saatSegarkan,
                modifier = isi
            )

            is KeadaanCuaca.Berhasil -> PullToRefreshBox(
                isRefreshing = keadaan.menyegarkan,
                onRefresh = saatSegarkan,
                modifier = isi
            ) {
                IsiCuaca(
                    daftar = keadaan.daftar,
                    terpilih = terpilih,
                    duaPanel = duaPanel,
                    fahrenheit = fahrenheit,
                    saatDipilih = { idTerpilih = it }
                )
            }
        }
    }
}

@Composable
private fun LayarMemuat(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator()
        Text(text = "Mengambil cuaca…")
    }
}

@Composable
private fun LayarGagal(pesan: String, saatCobaLagi: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = pesan, textAlign = TextAlign.Center)
        Button(onClick = saatCobaLagi) { Text(text = "Coba lagi") }
    }
}

@Composable
private fun IsiCuaca(
    daftar: List<Cuaca>,
    terpilih: Cuaca?,
    duaPanel: Boolean,
    fahrenheit: Boolean,
    saatDipilih: (Int) -> Unit
) {
    if (duaPanel) {
        val tampil = terpilih ?: daftar.first()
        Row(modifier = Modifier.fillMaxSize()) {
            DaftarKota(
                daftar = daftar,
                idTerpilih = tampil.id,
                fahrenheit = fahrenheit,
                saatDipilih = saatDipilih,
                modifier = Modifier.weight(2f)
            )
            VerticalDivider()
            DetailCuaca(
                cuaca = tampil,
                fahrenheit = fahrenheit,
                modifier = Modifier.weight(3f)
            )
        }
    } else if (terpilih != null) {
        DetailCuaca(
            cuaca = terpilih,
            fahrenheit = fahrenheit,
            modifier = Modifier.fillMaxSize()
        )
    } else {
        DaftarKota(
            daftar = daftar,
            idTerpilih = null,
            fahrenheit = fahrenheit,
            saatDipilih = saatDipilih,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun DaftarKota(
    daftar: List<Cuaca>,
    idTerpilih: Int?,
    fahrenheit: Boolean,
    saatDipilih: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(modifier = modifier) {
        items(items = daftar, key = { it.id }) { cuaca ->
            ListItem(
                headlineContent = { Text(text = cuaca.kota) },
                supportingContent = { Text(text = cuaca.keadaan) },
                trailingContent = {
                    Text(
                        text = tulisSuhu(cuaca.suhu, fahrenheit),
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                colors = if (cuaca.id == idTerpilih) {
                    ListItemDefaults.colors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        headlineColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        supportingColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        trailingIconColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                } else {
                    ListItemDefaults.colors()
                },
                modifier = Modifier.clickable { saatDipilih(cuaca.id) }
            )
        }
        item {
            SumberData(
                diambil = daftar.minOf { it.diambil },
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}

@Composable
fun DetailCuaca(cuaca: Cuaca, fahrenheit: Boolean, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text(text = cuaca.kota, style = MaterialTheme.typography.titleLarge)
                Text(
                    text = tulisSuhu(cuaca.suhu, fahrenheit),
                    style = MaterialTheme.typography.displayLarge
                )
                Text(text = cuaca.keadaan)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            KartuInfo(
                judul = "Kelembapan",
                nilai = "${cuaca.kelembapan}%",
                modifier = Modifier.weight(1f)
            )
            KartuInfo(
                judul = "Angin",
                nilai = "${cuaca.angin} km/jam",
                modifier = Modifier.weight(1f)
            )
        }
        for ((hari, suhu) in cuaca.perkiraan) {
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(text = hari, modifier = Modifier.weight(1f))
                Text(
                    text = tulisSuhu(suhu, fahrenheit),
                    color = MaterialTheme.colorScheme.tertiary
                )
            }
        }
        SumberData(diambil = cuaca.diambil)
    }
}

/** Open-Meteo mewajibkan tautan ini di dekat datanya. */
@Composable
private fun SumberData(diambil: Long, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(
            text = tulisDiperbarui(diambil = diambil, sekarang = System.currentTimeMillis()),
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            text = buildAnnotatedString {
                withLink(LinkAnnotation.Url("https://open-meteo.com/")) {
                    append("Data cuaca: Open-Meteo.com")
                }
            },
            style = MaterialTheme.typography.bodyMedium.copy(
                textDecoration = TextDecoration.Underline
            )
        )
    }
}

@Composable
private fun KartuInfo(judul: String, nilai: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = judul,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(text = nilai, style = MaterialTheme.typography.titleLarge)
        }
    }
}

private val contohDaftar = semuaKota.mapIndexed { nomor, kota ->
    Cuaca(
        id = kota.id,
        kota = kota.nama,
        suhu = 32 - nomor,
        keadaan = if (nomor % 2 == 0) "Cerah" else "Hujan ringan",
        kelembapan = 70 + nomor,
        angin = 8 + nomor,
        perkiraan = listOf(Perkiraan("Senin", 32), Perkiraan("Selasa", 31)),
        diambil = 1_798_345_800_000
    )
}

@Composable
private fun Contoh(keadaan: KeadaanCuaca, duaPanel: Boolean = false) {
    CuacaKotaTheme {
        KerangkaCuaca(
            keadaan = keadaan,
            duaPanel = duaPanel,
            fahrenheit = false,
            saatBukaTema = {},
            saatSegarkan = {},
            saatPesanSelesai = {}
        )
    }
}

@Preview(name = "Memuat", widthDp = 360, heightDp = 560)
@Composable
private fun MemuatPreview() = Contoh(KeadaanCuaca.Memuat)

@Preview(name = "Gagal", widthDp = 360, heightDp = 560)
@Composable
private fun GagalPreview() = Contoh(KeadaanCuaca.Gagal(Masalah.INTERNET))

@Preview(name = "Berhasil", widthDp = 360, heightDp = 560)
@Preview(
    name = "Berhasil gelap",
    widthDp = 360,
    heightDp = 560,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun BerhasilPreview() = Contoh(KeadaanCuaca.Berhasil(contohDaftar))

@Preview(name = "Tablet", widthDp = 840, heightDp = 560)
@Composable
private fun TabletPreview() = Contoh(KeadaanCuaca.Berhasil(contohDaftar), duaPanel = true)
