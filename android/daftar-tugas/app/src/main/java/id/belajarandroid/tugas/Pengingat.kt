package id.belajarandroid.tugas

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationManagerCompat
import androidx.core.net.toUri
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

const val EXTRA_ID = "id"
const val AKSI_INGATKAN = "id.belajarandroid.tugas.INGATKAN"
const val AKSI_SELESAI = "id.belajarandroid.tugas.SELESAI"

/** Sepuluh menit adalah jeda terkecil yang diizinkan Android tanpa izin khusus. */
private const val BOLEH_TERLAMBAT = 10 * 60 * 1000L

interface Pengingat {
    /** Alarm lama tugas yang sama akan diganti. Kalau sudah lewat, langsung diingatkan. */
    fun pasang(id: Long, waktu: Long)

    /** Membatalkan alarm dan menghapus notifikasi yang sudah tampil. */
    fun batalkan(id: Long)
}

class PengingatAlarm @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val jam: Jam
) : Pengingat {
    private val alarm = context.getSystemService(AlarmManager::class.java)

    override fun pasang(id: Long, waktu: Long) {
        val titipan = context.titipanSiaran(AKSI_INGATKAN, id)
        if (waktu <= jam.sekarang()) {
            titipan.send() // Terlewat, misalnya saat HP mati. Jangan menunggu lagi.
        } else {
            alarm.setWindow(AlarmManager.RTC_WAKEUP, waktu, BOLEH_TERLAMBAT, titipan)
        }
    }

    override fun batalkan(id: Long) {
        alarm.cancel(context.titipanSiaran(AKSI_INGATKAN, id))
        NotificationManagerCompat.from(context).cancel(id.toInt())
    }
}

/** Alamat di data membuat titipan setiap tugas berbeda. Extra saja tidak cukup. */
fun Context.titipanSiaran(aksi: String, id: Long): PendingIntent = PendingIntent.getBroadcast(
    this,
    0,
    Intent(aksi, alamat(id), this, PengingatReceiver::class.java).putExtra(EXTRA_ID, id),
    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
)

fun alamat(id: Long) = "tugas:$id".toUri()
