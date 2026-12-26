package id.belajarandroid.toko

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import id.belajarandroid.toko.ui.theme.InfoTokoTheme

class PesananActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val menu = intent.getStringExtra(EXTRA_MENU) ?: "-"
        val jumlah = intent.getIntExtra(EXTRA_JUMLAH, 1)

        enableEdgeToEdge()
        setContent {
            InfoTokoTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    LayarPesanan(
                        menu = menu,
                        jumlah = jumlah,
                        saatKembali = { finish() },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }

    companion object {
        private const val EXTRA_MENU = "menu"
        private const val EXTRA_JUMLAH = "jumlah"

        fun buatIntent(context: Context, menu: String, jumlah: Int): Intent =
            Intent(context, PesananActivity::class.java).apply {
                putExtra(EXTRA_MENU, menu)
                putExtra(EXTRA_JUMLAH, jumlah)
            }
    }
}

@Composable
fun LayarPesanan(
    menu: String,
    jumlah: Int,
    saatKembali: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = stringResource(R.string.judul_pesanan),
            style = MaterialTheme.typography.headlineMedium
        )
        Text(text = stringResource(R.string.rincian_pesanan, menu, jumlah))
        Button(onClick = saatKembali) {
            Text(text = stringResource(R.string.kembali))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LayarPesananPreview() {
    InfoTokoTheme {
        LayarPesanan(menu = "Kopi susu", jumlah = 2, saatKembali = {})
    }
}
