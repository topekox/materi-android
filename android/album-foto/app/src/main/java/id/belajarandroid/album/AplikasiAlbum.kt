package id.belajarandroid.album

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@HiltAndroidApp
class AplikasiAlbum : Application() {
    @Inject
    lateinit var repository: AlbumRepository

    @Inject
    lateinit var lingkupAplikasi: CoroutineScope

    override fun onCreate() {
        super.onCreate()
        // Sisa file kalau aplikasinya tertutup sebelum sempat membersihkan.
        lingkupAplikasi.launch { repository.bersihkan() }
    }
}
