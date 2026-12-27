package id.belajarandroid.tugas

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@HiltAndroidApp
class AplikasiTugas : Application() {
    @Inject
    lateinit var repository: TugasRepository

    @Inject
    lateinit var lingkupAplikasi: CoroutineScope

    override fun onCreate() {
        super.onCreate()
        buatChannel()
        // Force stop menghapus semua alarm. Pasang lagi begitu aplikasinya dibuka.
        lingkupAplikasi.launch { repository.pasangUlangPengingat() }
    }
}
