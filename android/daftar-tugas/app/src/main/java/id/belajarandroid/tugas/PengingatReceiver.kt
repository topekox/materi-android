package id.belajarandroid.tugas

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@AndroidEntryPoint
class PengingatReceiver : BroadcastReceiver() {
    @Inject
    lateinit var repository: TugasRepository

    @Inject
    lateinit var lingkupAplikasi: CoroutineScope

    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getLongExtra(EXTRA_ID, 0)
        // Tanpa goAsync, proses aplikasi bisa dihentikan sebelum database selesai.
        val tugasLatar = goAsync()
        lingkupAplikasi.launch {
            try {
                when (intent.action) {
                    AKSI_INGATKAN ->
                        repository.tandaiDiingatkan(id)?.let { context.tampilkanPengingat(it) }
                    AKSI_SELESAI -> repository.ubahSelesai(id, selesai = true)
                    Intent.ACTION_BOOT_COMPLETED -> repository.pasangUlangPengingat()
                }
            } finally {
                tugasLatar.finish()
            }
        }
    }
}
