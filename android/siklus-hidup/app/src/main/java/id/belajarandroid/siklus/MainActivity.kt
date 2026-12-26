package id.belajarandroid.siklus

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import id.belajarandroid.siklus.ui.theme.SiklusHidupTheme

private const val TAG = "SiklusHidup"

class MainActivity : ComponentActivity() {
    private var jumlahTampil by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate, dibuat ulang: ${savedInstanceState != null}")
        enableEdgeToEdge()
        setContent {
            SiklusHidupTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    LayarHitungan(
                        jumlahTampil = jumlahTampil,
                        saatTutup = { finish() },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        jumlahTampil++
        Log.d(TAG, "onStart")
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume")
    }

    override fun onPause() {
        Log.d(TAG, "onPause")
        super.onPause()
    }

    override fun onStop() {
        Log.d(TAG, "onStop")
        super.onStop()
    }

    override fun onRestart() {
        super.onRestart()
        Log.d(TAG, "onRestart")
    }

    override fun onDestroy() {
        Log.d(TAG, "onDestroy, ditutup: $isFinishing")
        super.onDestroy()
    }
}

@Composable
fun LayarHitungan(
    jumlahTampil: Int,
    saatTutup: () -> Unit,
    modifier: Modifier = Modifier
) {
    var biasa by remember { mutableIntStateOf(0) }
    var tersimpan by rememberSaveable { mutableIntStateOf(0) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)
    ) {
        Text(text = stringResource(R.string.tampil, jumlahTampil))
        Text(
            text = stringResource(R.string.hitungan_biasa, biasa),
            style = MaterialTheme.typography.headlineSmall
        )
        Text(
            text = stringResource(R.string.hitungan_tersimpan, tersimpan),
            style = MaterialTheme.typography.headlineSmall
        )
        Button(
            onClick = {
                biasa++
                tersimpan++
            }
        ) {
            Text(text = stringResource(R.string.tambah))
        }
        OutlinedButton(onClick = saatTutup) {
            Text(text = stringResource(R.string.tutup))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LayarHitunganPreview() {
    SiklusHidupTheme {
        LayarHitungan(jumlahTampil = 1, saatTutup = {})
    }
}
