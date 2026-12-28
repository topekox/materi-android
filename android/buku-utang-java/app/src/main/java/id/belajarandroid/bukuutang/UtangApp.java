package id.belajarandroid.bukuutang;

import android.app.Application;

import dagger.hilt.android.HiltAndroidApp;

@HiltAndroidApp
public class UtangApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        Notifikasi.buatChannel(this);
        JadwalPengingat.pasang(this);
    }
}
