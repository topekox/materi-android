package id.belajarandroid.pengingat

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.SystemClock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

const val EXTRA_PESAN = "pesan"

private val _sedangMenunggu = MutableStateFlow(false)
val sedangMenunggu: StateFlow<Boolean> = _sedangMenunggu.asStateFlow()

fun Context.pasangPengingat(pesan: String, detik: Int) {
    val titipan = PendingIntent.getBroadcast(
        this,
        0,
        intentPengingat().putExtra(EXTRA_PESAN, pesan),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
    getSystemService(AlarmManager::class.java).setAndAllowWhileIdle(
        AlarmManager.ELAPSED_REALTIME_WAKEUP,
        SystemClock.elapsedRealtime() + detik * 1000L,
        titipan
    )
    periksaPengingat()
}

fun Context.hapusPengingat() {
    titipanYangAda()?.let { titipan ->
        getSystemService(AlarmManager::class.java).cancel(titipan)
        titipan.cancel()
    }
    periksaPengingat()
}

fun Context.periksaPengingat() {
    _sedangMenunggu.value = titipanYangAda() != null
}

/** Titipan yang sudah pernah dibuat, atau null kalau tidak ada pengingat. */
private fun Context.titipanYangAda(): PendingIntent? = PendingIntent.getBroadcast(
    this,
    0,
    intentPengingat(),
    PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
)

private fun Context.intentPengingat() = Intent(this, PengingatReceiver::class.java)
