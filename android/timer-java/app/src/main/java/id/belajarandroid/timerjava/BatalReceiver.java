package id.belajarandroid.timerjava;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Menerima tombol Batal di notifikasi. */
public class BatalReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        context.stopService(new Intent(context, TimerService.class));
    }
}
