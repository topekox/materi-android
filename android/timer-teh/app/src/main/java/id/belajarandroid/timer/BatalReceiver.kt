package id.belajarandroid.timer

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class BatalReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        context.stopService(Intent(context, TimerService::class.java))
    }
}
