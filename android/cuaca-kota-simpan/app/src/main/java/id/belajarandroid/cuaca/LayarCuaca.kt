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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.window.core.layout.WindowSizeClass
import id.belajarandroid.cuaca.ui.theme.CuacaKotaTheme

@Composable
fun LayarCuaca(fahrenheit: Boolean, saatBukaTema: () -> Unit) {
    val ukuran = currentWindowAdaptiveInfo().windowSizeClass
    val duaPanel = ukuran.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND)

    KerangkaCuaca(duaPanel = duaPanel, fahrenheit = fahrenheit, saatBukaTema = saatBukaTema)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KerangkaCuaca(duaPanel: Boolean, fahrenheit: Boolean, saatBukaTema: () -> Unit) {
    var idTerpilih by rememberSaveable { mutableStateOf<Int?>(null) }
    val terpilih = semuaCuaca.find { it.id == idTerpilih }
    val hanyaDetail = !duaPanel && terpilih != null

    BackHandler(enabled = hanyaDetail) { idTerpilih = null }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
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

        if (duaPanel) {
            val tampil = terpilih ?: semuaCuaca.first()
            Row(modifier = isi) {
                DaftarKota(
                    idTerpilih = tampil.id,
                    fahrenheit = fahrenheit,
                    saatDipilih = { idTerpilih = it },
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
            DetailCuaca(cuaca = terpilih, fahrenheit = fahrenheit, modifier = isi)
        } else {
            DaftarKota(
                idTerpilih = null,
                fahrenheit = fahrenheit,
                saatDipilih = { idTerpilih = it },
                modifier = isi
            )
        }
    }
}

@Composable
fun DaftarKota(
    idTerpilih: Int?,
    fahrenheit: Boolean,
    saatDipilih: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(modifier = modifier) {
        items(items = semuaCuaca, key = { it.id }) { cuaca ->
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

@Preview(name = "HP", widthDp = 360, heightDp = 560)
@Preview(
    name = "HP gelap",
    widthDp = 360,
    heightDp = 560,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun HpPreview() {
    CuacaKotaTheme {
        KerangkaCuaca(duaPanel = false, fahrenheit = false, saatBukaTema = {})
    }
}

@Preview(name = "Tablet", widthDp = 840, heightDp = 560)
@Composable
private fun TabletPreview() {
    CuacaKotaTheme {
        KerangkaCuaca(duaPanel = true, fahrenheit = true, saatBukaTema = {})
    }
}
