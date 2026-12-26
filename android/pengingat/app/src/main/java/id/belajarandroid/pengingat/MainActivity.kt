package id.belajarandroid.pengingat

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.belajarandroid.pengingat.ui.theme.PengingatTheme

class MainActivity : ComponentActivity() {
    private var pesanTerakhir by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        pesanTerakhir = intent.getStringExtra(EXTRA_PESAN)
        enableEdgeToEdge()
        setContent {
            PengingatTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    LayarPengingat(
                        pesanTerakhir = pesanTerakhir,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        pesanTerakhir = intent.getStringExtra(EXTRA_PESAN)
    }
}

@Composable
fun LayarPengingat(pesanTerakhir: String?, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val menunggu by sedangMenunggu.collectAsStateWithLifecycle()
    var pesan by rememberSaveable { mutableStateOf("") }
    var detikDipilih by rememberSaveable { mutableIntStateOf(0) }
    var izinDitolak by rememberSaveable { mutableStateOf(false) }

    LifecycleResumeEffect(Unit) {
        context.periksaPengingat()
        if (context.bolehMemberiTahu()) izinDitolak = false
        onPauseOrDispose { }
    }

    val peminta = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { diizinkan ->
        izinDitolak = !diizinkan
        if (diizinkan) context.pasangPengingat(pesan.trim(), detikDipilih)
    }

    IsiPengingat(
        pesan = pesan,
        pesanTerakhir = pesanTerakhir,
        menunggu = menunggu,
        izinDitolak = izinDitolak,
        saatPesanBerubah = { pesan = it },
        saatPilihWaktu = { detik ->
            detikDipilih = detik
            if (context.bolehMemberiTahu()) {
                context.pasangPengingat(pesan.trim(), detik)
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                peminta.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        },
        saatBatalkan = { context.hapusPengingat() },
        saatBukaPengaturan = { context.bukaPengaturanAplikasi() },
        modifier = modifier
    )
}

@Composable
fun IsiPengingat(
    pesan: String,
    pesanTerakhir: String?,
    menunggu: Boolean,
    izinDitolak: Boolean,
    saatPesanBerubah: (String) -> Unit,
    saatPilihWaktu: (Int) -> Unit,
    saatBatalkan: () -> Unit,
    saatBukaPengaturan: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (pesanTerakhir != null) {
            Text(text = stringResource(R.string.baru_diingatkan, pesanTerakhir))
        }
        if (menunggu) {
            Text(
                text = stringResource(R.string.menunggu),
                style = MaterialTheme.typography.headlineSmall
            )
            OutlinedButton(onClick = saatBatalkan) {
                Text(text = stringResource(R.string.batalkan))
            }
        } else {
            Text(
                text = stringResource(R.string.judul),
                style = MaterialTheme.typography.headlineSmall
            )
            OutlinedTextField(
                value = pesan,
                onValueChange = saatPesanBerubah,
                placeholder = { Text(text = stringResource(R.string.contoh_pesan)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Text(text = stringResource(R.string.pilih_waktu))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TombolWaktu(stringResource(R.string.sepuluh_detik), pesan) { saatPilihWaktu(10) }
                TombolWaktu(stringResource(R.string.satu_menit), pesan) { saatPilihWaktu(60) }
                TombolWaktu(stringResource(R.string.satu_jam), pesan) { saatPilihWaktu(3600) }
            }
        }
        if (izinDitolak) {
            Text(text = stringResource(R.string.izin_ditolak))
            OutlinedButton(onClick = saatBukaPengaturan) {
                Text(text = stringResource(R.string.buka_pengaturan))
            }
        }
    }
}

@Composable
fun TombolWaktu(teks: String, pesan: String, saatDitekan: () -> Unit) {
    Button(onClick = saatDitekan, enabled = pesan.isNotBlank()) {
        Text(text = teks)
    }
}

@Preview(showBackground = true)
@Composable
fun IsiPengingatPreview() {
    PengingatTheme {
        IsiPengingat(
            pesan = "Minum air",
            pesanTerakhir = null,
            menunggu = false,
            izinDitolak = false,
            saatPesanBerubah = {},
            saatPilihWaktu = {},
            saatBatalkan = {},
            saatBukaPengaturan = {}
        )
    }
}
