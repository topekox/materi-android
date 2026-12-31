package id.belajarandroid.absensi

import android.app.Application
import android.system.Os
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class AplikasiAbsensi : Application() {
    override fun onCreate() {
        super.onCreate()
        // Harus dipasang sebelum ONNX Runtime dimuat.
        Os.setenv("ORT_DISABLE_TELEMETRY", "1", true)
    }
}
