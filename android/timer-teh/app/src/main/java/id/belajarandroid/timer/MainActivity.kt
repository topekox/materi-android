package id.belajarandroid.timer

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.belajarandroid.timer.ui.theme.TimerTehTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buatChannel()
        enableEdgeToEdge()
        setContent {
            TimerTehTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    LayarTimer(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun LayarTimer(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val sisa by TimerService.sisa.collectAsStateWithLifecycle()
    var bolehMemberiTahu by remember { mutableStateOf(context.bolehMemberiTahu()) }
    val intentTimer = Intent(context, TimerService::class.java)

    LifecycleResumeEffect(Unit) {
        bolehMemberiTahu = context.bolehMemberiTahu()
        onPauseOrDispose { }
    }

    val peminta = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { diizinkan ->
        bolehMemberiTahu = diizinkan
        // Timer tetap berjalan meskipun notifikasinya ditolak.
        ContextCompat.startForegroundService(context, intentTimer)
    }

    IsiTimer(
        sisa = sisa,
        bolehMemberiTahu = bolehMemberiTahu,
        saatMulai = {
            if (!bolehMemberiTahu && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                peminta.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                ContextCompat.startForegroundService(context, intentTimer)
            }
        },
        saatBatal = { context.stopService(intentTimer) },
        modifier = modifier
    )
}

@Composable
fun IsiTimer(
    sisa: Int?,
    bolehMemberiTahu: Boolean,
    saatMulai: () -> Unit,
    saatBatal: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
    ) {
        if (sisa == null) {
            Text(text = stringResource(R.string.siap))
            Button(onClick = saatMulai) { Text(text = stringResource(R.string.mulai)) }
        } else {
            Text(
                text = stringResource(R.string.sisa_waktu, sisa),
                style = MaterialTheme.typography.headlineMedium
            )
            OutlinedButton(onClick = saatBatal) { Text(text = stringResource(R.string.batal)) }
            if (!bolehMemberiTahu) {
                Text(text = stringResource(R.string.tanpa_notifikasi))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun IsiTimerPreview() {
    TimerTehTheme {
        IsiTimer(sisa = 12, bolehMemberiTahu = true, saatMulai = {}, saatBatal = {})
    }
}
