package id.belajarandroid.daftarkontak

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import androidx.fragment.app.commit
import id.belajarandroid.daftarkontak.databinding.ActivityUtamaBinding

class UtamaActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val binding = ActivityUtamaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val batas = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or
                    WindowInsetsCompat.Type.displayCutout() or
                    WindowInsetsCompat.Type.ime()
            )
            view.updatePadding(batas.left, batas.top, batas.right, batas.bottom)
            WindowInsetsCompat.CONSUMED
        }
    }
}

// Dipakai semua Fragment untuk berpindah layar.
fun Fragment.buka(tujuan: Fragment) {
    parentFragmentManager.commit {
        setReorderingAllowed(true)
        replace(R.id.wadah, tujuan)
        addToBackStack(null)
    }
}
