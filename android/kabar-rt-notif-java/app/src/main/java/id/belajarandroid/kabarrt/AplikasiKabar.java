package id.belajarandroid.kabarrt;

import android.app.Application;

public class AplikasiKabar extends Application {

    /** Berjalan juga saat Android membuka aplikasi hanya untuk menerima pesan. */
    @Override
    public void onCreate() {
        super.onCreate();
        Pemberitahuan.buatChannel(this);
    }
}
