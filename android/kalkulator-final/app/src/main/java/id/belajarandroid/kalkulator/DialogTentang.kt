package id.belajarandroid.kalkulator

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import id.belajarandroid.kalkulator.ui.theme.KalkulatorTheme

const val ALAMAT_PRIVASI =
    "https://topekox.github.io/materi-android/rilis/kebijakan-privasi-kalkulator/"

@Composable
fun DialogTentang(versi: String, saatTutup: () -> Unit) {
    val pembukaTautan = LocalUriHandler.current
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = saatTutup,
        title = { Text(text = "Tentang Kalkulator") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(text = "Versi $versi")
                Text(text = "Hitunganmu hanya diproses di HP ini. Tidak ada data yang dikumpulkan.")
            }
        },
        confirmButton = {
            TextButton(onClick = saatTutup) { Text(text = "Tutup") }
        },
        dismissButton = {
            TextButton(
                onClick = {
                    try {
                        pembukaTautan.openUri(ALAMAT_PRIVASI)
                    } catch (_: IllegalArgumentException) {
                        // Tidak ada aplikasi yang bisa membuka alamat web.
                        Toast.makeText(context, "Tidak ada browser di HP ini", Toast.LENGTH_SHORT).show()
                    }
                }
            ) {
                Text(text = "Kebijakan privasi")
            }
        }
    )
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun DialogTentangPreview() {
    KalkulatorTheme {
        DialogTentang(versi = "1.2", saatTutup = {})
    }
}
