package id.belajarandroid.pengingat

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class PengingatReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pesan = intent.getStringExtra(EXTRA_PESAN) ?: return
        context.tampilkanPengingat(pesan)
        context.hapusPengingat()
    }
}
