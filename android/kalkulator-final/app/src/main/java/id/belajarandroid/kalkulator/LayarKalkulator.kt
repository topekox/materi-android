package id.belajarandroid.kalkulator

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.window.core.layout.WindowSizeClass
import id.belajarandroid.kalkulator.ui.theme.KalkulatorTheme

@Composable
fun LayarKalkulator(saatGantiTema: () -> Unit, viewModel: KalkulatorViewModel = viewModel()) {
    val keadaan by viewModel.keadaan.collectAsStateWithLifecycle()
    val ukuran = currentWindowAdaptiveInfo().windowSizeClass
    val pendek = !ukuran.isHeightAtLeastBreakpoint(WindowSizeClass.HEIGHT_DP_MEDIUM_LOWER_BOUND)

    var tentangTampil by rememberSaveable { mutableStateOf(false) }
    if (tentangTampil) {
        DialogTentang(versi = BuildConfig.VERSION_NAME, saatTutup = { tentangTampil = false })
    }

    IsiKalkulator(
        keadaan = keadaan,
        bersebelahan = pendek,
        saatDitekan = viewModel::tekan,
        saatGantiTema = saatGantiTema,
        saatTentang = { tentangTampil = true }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IsiKalkulator(
    keadaan: Kalkulator,
    bersebelahan: Boolean,
    saatDitekan: (Tombol) -> Unit,
    saatGantiTema: () -> Unit,
    saatTentang: () -> Unit
) {
    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = { Text(text = "Kalkulator") },
                windowInsets = WindowInsets.safeDrawing.only(
                    WindowInsetsSides.Horizontal + WindowInsetsSides.Top
                ),
                actions = {
                    IconButton(onClick = saatGantiTema) {
                        Icon(
                            painter = painterResource(R.drawable.ic_tema),
                            contentDescription = "Ganti tema"
                        )
                    }
                    IconButton(onClick = saatTentang) {
                        Icon(
                            painter = painterResource(R.drawable.ic_info),
                            contentDescription = "Tentang aplikasi"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        val isi = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .padding(horizontal = 16.dp)
            .padding(bottom = 16.dp)

        if (bersebelahan) {
            Row(modifier = isi, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                LayarAngka(keadaan = keadaan, modifier = Modifier.weight(1f))
                PapanTombol(
                    saatDitekan = saatDitekan,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            }
        } else {
            Column(modifier = isi, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                LayarAngka(keadaan = keadaan, modifier = Modifier.weight(2f))
                PapanTombol(saatDitekan = saatDitekan, modifier = Modifier.weight(3f))
            }
        }
    }
}

@Composable
private fun LayarAngka(keadaan: Kalkulator, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth(), horizontalAlignment = Alignment.End) {
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            reverseLayout = true
        ) {
            items(items = keadaan.riwayat) { catatan ->
                Text(
                    text = catatan,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.End
                )
            }
        }
        Text(
            text = rapikan(keadaan.ekspresi).ifEmpty { "0" },
            autoSize = TextAutoSize.StepBased(minFontSize = 12.sp, maxFontSize = 44.sp),
            lineHeight = 1.2.em,
            maxLines = 3,
            textAlign = TextAlign.End
        )
        Text(
            text = keadaan.pesan ?: keadaan.pratinjau,
            color = if (keadaan.pesan != null) {
                MaterialTheme.colorScheme.error
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            maxLines = 1,
            style = MaterialTheme.typography.titleLarge
        )
    }
}

private val contoh = Kalkulator(ekspresi = "12500×3+750", riwayat = listOf("2 + 3 × 4 = 14"))

@Preview(name = "Terang", widthDp = 360, heightDp = 640)
@Preview(
    name = "Gelap",
    widthDp = 360,
    heightDp = 640,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun TegakPreview() {
    KalkulatorTheme {
        IsiKalkulator(
            keadaan = contoh,
            bersebelahan = false,
            saatDitekan = {},
            saatGantiTema = {},
            saatTentang = {}
        )
    }
}

@Preview(name = "Mendatar", widthDp = 800, heightDp = 360)
@Composable
private fun MendatarPreview() {
    KalkulatorTheme {
        IsiKalkulator(
            keadaan = contoh,
            bersebelahan = true,
            saatDitekan = {},
            saatGantiTema = {},
            saatTentang = {}
        )
    }
}
