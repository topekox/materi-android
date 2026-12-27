package id.belajarandroid.baca

import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.net.toUri
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isInvisible
import androidx.core.view.isVisible
import androidx.core.view.updatePadding
import com.google.android.material.snackbar.Snackbar
import id.belajarandroid.baca.databinding.ActivityBacaBinding

class BacaActivity : AppCompatActivity() {
    private lateinit var binding: ActivityBacaBinding
    private var gagal = false

    private val tombolKembali = object : OnBackPressedCallback(false) {
        override fun handleOnBackPressed() = binding.web.goBack()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityBacaBinding.inflate(layoutInflater)
        setContentView(binding.root)
        aturJarakTepi()
        siapkanWeb()
        siapkanMenu()
        onBackPressedDispatcher.addCallback(this, tombolKembali)

        if (savedInstanceState == null || binding.web.restoreState(savedInstanceState) == null) {
            binding.web.loadUrl(ALAMAT_BLOG)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        binding.web.saveState(outState)
    }

    override fun onDestroy() {
        binding.wadah.removeView(binding.web)
        binding.web.destroy()
        super.onDestroy()
    }

    // JavaScript dinyalakan karena hanya halaman blog kita yang dibuka di sini.
    @SuppressLint("SetJavaScriptEnabled")
    private fun siapkanWeb() = with(binding.web) {
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        webViewClient = PengaturHalaman()
        webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView, newProgress: Int) {
                binding.kemajuan.setProgressCompat(newProgress, true)
                binding.kemajuan.isInvisible = newProgress == 100
            }

            override fun onReceivedTitle(view: WebView, title: String) {
                // Saat gagal, judulnya "Webpage not available" dari WebView.
                if (!gagal) binding.bilahAtas.title = title
            }
        }
    }

    private fun siapkanMenu() {
        binding.tombolCobaLagi.setOnClickListener { binding.web.reload() }
        binding.bilahAtas.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.muatUlang -> binding.web.reload()
                R.id.bukaDiBrowser -> bukaDiLuar(alamatSekarang())
                R.id.bantuan -> binding.web.loadUrl(ALAMAT_BANTUAN)
            }
            true
        }
    }

    // Halaman bantuan hanya ada di dalam aplikasi, jadi gantinya halaman depan blog.
    private fun alamatSekarang(): String =
        binding.web.url?.takeIf { tujuanTautan(it) == Tujuan.DI_APLIKASI } ?: ALAMAT_BLOG

    private inner class PengaturHalaman : WebViewClient() {
        // true berarti kita yang mengurus tautannya, bukan WebView.
        override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
            val alamat = request.url.toString()
            return when (tujuanTautan(alamat)) {
                Tujuan.DI_APLIKASI -> false
                Tujuan.DI_LUAR -> {
                    bukaDiLuar(alamat)
                    true
                }
                Tujuan.TOLAK -> true
            }
        }

        override fun onPageStarted(view: WebView, url: String, favicon: Bitmap?) {
            gagal = false
        }

        // Dipanggil juga untuk gambar atau font yang gagal, jadi periksa isForMainFrame.
        override fun onReceivedError(
            view: WebView,
            request: WebResourceRequest,
            error: WebResourceError
        ) {
            if (request.isForMainFrame) {
                gagal = true
                tampilkanHasil()
            }
        }

        override fun onPageFinished(view: WebView, url: String) = tampilkanHasil()

        override fun doUpdateVisitedHistory(view: WebView, url: String, isReload: Boolean) {
            tombolKembali.isEnabled = view.canGoBack()
        }
    }

    private fun tampilkanHasil() {
        binding.web.isInvisible = gagal
        binding.panelGagal.isVisible = gagal
        if (gagal) binding.bilahAtas.setTitle(R.string.app_name)
    }

    private fun bukaDiLuar(alamat: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, alamat.toUri()))
        } catch (_: ActivityNotFoundException) {
            Snackbar.make(binding.root, R.string.tidak_ada_aplikasi, Snackbar.LENGTH_LONG).show()
        }
    }

    private fun aturJarakTepi() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val batas = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or
                    WindowInsetsCompat.Type.displayCutout() or
                    WindowInsetsCompat.Type.ime()
            )
            view.updatePadding(batas.left, batas.top, batas.right, batas.bottom)
            // Jaraknya sudah dipakai, jangan sampai WebView menambahkannya lagi.
            WindowInsetsCompat.CONSUMED
        }
    }
}
