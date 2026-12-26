package id.belajarandroid.toko

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import id.belajarandroid.toko.ui.theme.InfoTokoTheme

private const val NOMOR = "0215550123"
private const val EMAIL = "halo@example.com"
private const val SITUS = "https://example.com"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            InfoTokoTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    LayarToko(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun LayarToko(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val subjek = stringResource(R.string.subjek_email)
    val isi = stringResource(R.string.isi_email)
    val teksBagikan = stringResource(R.string.teks_bagikan, SITUS)
    val kopiSusu = stringResource(R.string.menu_kopi_susu)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(R.string.nama_toko),
            style = MaterialTheme.typography.headlineMedium
        )
        TombolAksi(stringResource(R.string.telepon)) { context.bukaTelepon(NOMOR) }
        TombolAksi(stringResource(R.string.email)) { context.tulisEmail(EMAIL, subjek, isi) }
        TombolAksi(stringResource(R.string.situs)) { context.bukaSitus(SITUS) }
        TombolAksi(stringResource(R.string.bagikan)) { context.bagikanTeks(teksBagikan) }
        Button(
            onClick = {
                context.startActivity(PesananActivity.buatIntent(context, kopiSusu, 2))
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = stringResource(R.string.pesan))
        }
    }
}

@Composable
fun TombolAksi(teks: String, saatDitekan: () -> Unit) {
    OutlinedButton(onClick = saatDitekan, modifier = Modifier.fillMaxWidth()) {
        Text(text = teks)
    }
}

@Preview(showBackground = true)
@Composable
fun LayarTokoPreview() {
    InfoTokoTheme {
        LayarToko()
    }
}
