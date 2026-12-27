package id.belajarandroid.catatan

import android.app.Application
import android.content.Context
import androidx.test.runner.AndroidJUnitRunner
import dagger.hilt.android.testing.HiltTestApplication

/** Mengganti AplikasiCatatan dengan Application khusus test dari Hilt. */
class PenjalanTest : AndroidJUnitRunner() {
    override fun newApplication(
        loader: ClassLoader?,
        className: String?,
        context: Context?
    ): Application = super.newApplication(loader, HiltTestApplication::class.java.name, context)
}
