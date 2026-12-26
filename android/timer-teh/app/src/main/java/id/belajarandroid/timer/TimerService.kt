package id.belajarandroid.timer

import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationManagerCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

private const val DURASI = 30

class TimerService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var hitungMundur: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        NotificationManagerCompat.from(this).cancel(ID_SELESAI)
        jadikanForeground()

        hitungMundur?.cancel()
        hitungMundur = scope.launch {
            for (detik in DURASI downTo 1) {
                _sisa.value = detik
                tampilkan(ID_BERJALAN, notifikasiBerjalan(detik))
                delay(1000)
            }
            tampilkan(ID_SELESAI, notifikasiSelesai())
            stopSelf()
        }
        return START_NOT_STICKY
    }

    override fun onTimeout(startId: Int) {
        stopSelf()
    }

    override fun onDestroy() {
        scope.cancel()
        _sisa.value = null
        super.onDestroy()
    }

    private fun jadikanForeground() {
        val notifikasi = notifikasiBerjalan(DURASI)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                ID_BERJALAN,
                notifikasi,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SHORT_SERVICE
            )
        } else {
            startForeground(ID_BERJALAN, notifikasi)
        }
    }

    companion object {
        private val _sisa = MutableStateFlow<Int?>(null)

        /** Sisa waktu dalam detik, atau null kalau timer tidak berjalan. */
        val sisa: StateFlow<Int?> = _sisa.asStateFlow()
    }
}
