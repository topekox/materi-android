package id.belajarandroid.kontak

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import id.belajarandroid.kontak.ui.theme.HitungKontakTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HitungKontakTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    LayarKontak(
                        activity = this,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun LayarKontak(activity: Activity, modifier: Modifier = Modifier) {
    var sudahDitolak by rememberSaveable { mutableStateOf(false) }
    var status by remember { mutableStateOf(activity.cekStatusIzin(sudahDitolak)) }
    var jumlah by remember { mutableStateOf<Int?>(null) }

    val peminta = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { diizinkan ->
        sudahDitolak = !diizinkan
        status = activity.cekStatusIzin(sudahDitolak)
    }

    // Periksa lagi setiap kali pengguna kembali, misalnya dari Pengaturan.
    LifecycleResumeEffect(Unit) {
        status = activity.cekStatusIzin(sudahDitolak)
        onPauseOrDispose { }
    }

    LaunchedEffect(status) {
        if (status == StatusIzin.DIIZINKAN) {
            jumlah = activity.hitungKontak()
        }
    }

    IsiLayar(
        status = status,
        jumlah = jumlah,
        saatMinta = { peminta.launch(IZIN_KONTAK) },
        saatBukaPengaturan = { activity.bukaPengaturanAplikasi() },
        modifier = modifier
    )
}

@Composable
fun IsiLayar(
    status: StatusIzin,
    jumlah: Int?,
    saatMinta: () -> Unit,
    saatBukaPengaturan: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(R.string.judul),
            style = MaterialTheme.typography.headlineSmall
        )
        when (status) {
            StatusIzin.BELUM_DIMINTA -> {
                Text(text = stringResource(R.string.belum_diminta))
                Button(onClick = saatMinta) { Text(text = stringResource(R.string.hitung)) }
            }

            StatusIzin.PERLU_PENJELASAN -> {
                Text(text = stringResource(R.string.penjelasan))
                Button(onClick = saatMinta) { Text(text = stringResource(R.string.izinkan)) }
            }

            StatusIzin.DITOLAK -> {
                Text(text = stringResource(R.string.ditolak))
                Button(onClick = saatBukaPengaturan) {
                    Text(text = stringResource(R.string.buka_pengaturan))
                }
            }

            StatusIzin.DIIZINKAN -> Text(
                text = if (jumlah == null) {
                    stringResource(R.string.menghitung)
                } else {
                    pluralStringResource(R.plurals.jumlah_kontak, jumlah, jumlah)
                }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun IsiLayarPreview() {
    HitungKontakTheme {
        IsiLayar(
            status = StatusIzin.PERLU_PENJELASAN,
            jumlah = null,
            saatMinta = {},
            saatBukaPengaturan = {}
        )
    }
}
