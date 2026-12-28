package id.belajarandroid.kabarrt;

import android.os.Handler;
import android.os.Looper;

import androidx.annotation.Nullable;

import java.util.concurrent.TimeoutException;

/** Meneruskan jawaban pertama saja: dari Firebase, atau dari batas waktu. */
final class BatasWaktu implements Selesai {

    private static final long BATAS = 15_000;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable habis = () -> kabari(new TimeoutException("Server belum menjawab"));
    private final Selesai tujuan;
    private boolean sudah;

    BatasWaktu(Selesai tujuan) {
        this.tujuan = tujuan;
        handler.postDelayed(habis, BATAS);
    }

    @Override
    public void kabari(@Nullable Exception kesalahan) {
        if (sudah) {
            return;
        }
        sudah = true;
        handler.removeCallbacks(habis);
        tujuan.kabari(kesalahan);
    }
}
