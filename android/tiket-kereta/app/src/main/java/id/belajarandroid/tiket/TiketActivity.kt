package id.belajarandroid.tiket

import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding

class TiketActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_tiket)

        // Jauhkan isi dari status bar, tombol navigasi, dan lubang kamera.
        ViewCompat.setOnApplyWindowInsetsListener(findViewById<View>(R.id.layarTiket)) { view, insets ->
            val batas = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            view.updatePadding(batas.left, batas.top, batas.right, batas.bottom)
            insets
        }
    }
}
