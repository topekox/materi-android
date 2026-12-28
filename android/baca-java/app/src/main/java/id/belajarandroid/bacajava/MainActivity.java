package id.belajarandroid.bacajava;

import android.annotation.SuppressLint;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import id.belajarandroid.bacajava.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    private static final String ALAMAT = "https://topekox.my.id/materi-android/";

    private ActivityMainBinding binding;
    private boolean gagal = false;

    private final OnBackPressedCallback mundur = new OnBackPressedCallback(false) {
        @Override
        public void handleOnBackPressed() {
            binding.halaman.goBack();
        }
    };

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets batas = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(batas.left, batas.top, batas.right, batas.bottom);
            return insets;
        });

        getOnBackPressedDispatcher().addCallback(this, mundur);
        // Menu dan pencarian di blog ini membutuhkan JavaScript.
        binding.halaman.getSettings().setJavaScriptEnabled(true);
        binding.halaman.setWebViewClient(new Pengawas());
        binding.halaman.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int persen) {
                binding.kemajuan.setProgress(persen);
                binding.kemajuan.setVisibility(persen < 100 ? View.VISIBLE : View.INVISIBLE);
            }
        });
        binding.tombolCobaLagi.setOnClickListener(v -> binding.halaman.reload());

        if (savedInstanceState == null || binding.halaman.restoreState(savedInstanceState) == null) {
            binding.halaman.loadUrl(ALAMAT);
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        binding.halaman.saveState(outState);
    }

    @Override
    protected void onDestroy() {
        binding.halaman.destroy();
        super.onDestroy();
    }

    private class Pengawas extends WebViewClient {

        @Override
        public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest permintaan) {
            Uri tujuan = permintaan.getUrl();
            if (Tautan.milikBlog(tujuan.toString())) {
                return false;
            }
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, tujuan));
            } catch (ActivityNotFoundException e) {
                // Tidak ada browser. Halamannya tetap di tempat.
            }
            return true;
        }

        @Override
        public void onPageStarted(WebView view, String alamat, Bitmap ikon) {
            gagal = false;
        }

        @Override
        public void onReceivedError(WebView view, WebResourceRequest permintaan, WebResourceError error) {
            // Gambar yang gagal dimuat tidak perlu menutup seluruh halaman.
            if (permintaan.isForMainFrame()) {
                gagal = true;
            }
        }

        @Override
        public void onPageFinished(WebView view, String alamat) {
            binding.panelGagal.setVisibility(gagal ? View.VISIBLE : View.GONE);
            binding.halaman.setVisibility(gagal ? View.INVISIBLE : View.VISIBLE);
        }

        @Override
        public void doUpdateVisitedHistory(WebView view, String alamat, boolean dimuatUlang) {
            mundur.setEnabled(view.canGoBack());
        }
    }
}
