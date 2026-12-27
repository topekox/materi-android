package id.belajarandroid.tugas

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dagger.hilt.android.AndroidEntryPoint
import id.belajarandroid.tugas.ui.theme.DaftarTugasTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private var idDariNotifikasi by mutableStateOf<Long?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Saat HP diputar, intent lama masih ada. Jangan dibuka dua kali.
        if (savedInstanceState == null) idDariNotifikasi = intent.idTugas()
        enableEdgeToEdge()
        setContent {
            DaftarTugasTheme {
                NavigasiTugas(
                    idDariNotifikasi = idDariNotifikasi,
                    saatDibuka = { idDariNotifikasi = null }
                )
            }
        }
    }

    /** Notifikasi diketuk saat aplikasinya sudah terbuka. */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        idDariNotifikasi = intent.idTugas()
    }

    private fun Intent.idTugas(): Long? = getLongExtra(EXTRA_ID, 0).takeIf { it != 0L }
}
