package id.belajarandroid.hitungprima;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import id.belajarandroid.hitungprima.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private ActivityMainBinding binding;
    private Future<?> pekerjaan;
    private int nomorPekerjaan = 0;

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

        binding.tombolMacet.setOnClickListener(v -> hitungDiMainThread());
        binding.tombolHitung.setOnClickListener(v -> hitungDiLatarBelakang());
        binding.tombolBatal.setOnClickListener(v -> batalkan());
    }

    /** Contoh yang salah: layar macet sampai hitungannya selesai. */
    private void hitungDiMainThread() {
        long mulai = SystemClock.elapsedRealtime();
        try {
            int jumlah = PenghitungPrima.hitung(batasDipilih(), persen -> { });
            tampilkanHasil(jumlah, SystemClock.elapsedRealtime() - mulai);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void hitungDiLatarBelakang() {
        int batas = batasDipilih();
        int nomor = ++nomorPekerjaan;
        aturTombol(true);
        tampilkanKemajuan(0);

        pekerjaan = executor.submit(() -> {
            long mulai = SystemClock.elapsedRealtime();
            try {
                int jumlah = PenghitungPrima.hitung(batas, persen ->
                        keLayar(nomor, () -> tampilkanKemajuan(persen)));
                long lama = SystemClock.elapsedRealtime() - mulai;
                keLayar(nomor, () -> {
                    tampilkanHasil(jumlah, lama);
                    aturTombol(false);
                });
            } catch (InterruptedException e) {
                // Dibatalkan. Tidak ada yang perlu ditampilkan dari sini.
            }
        });
    }

    /** Menjalankan perubahan layar di main thread, kecuali pekerjaannya sudah dibatalkan. */
    private void keLayar(int nomor, Runnable perubahan) {
        mainHandler.post(() -> {
            if (nomor == nomorPekerjaan) {
                perubahan.run();
            }
        });
    }

    private void batalkan() {
        nomorPekerjaan++;
        pekerjaan.cancel(true);
        binding.teksHasil.setText(R.string.dibatalkan);
        binding.kemajuan.setProgress(0);
        aturTombol(false);
    }

    private void tampilkanKemajuan(int persen) {
        binding.teksHasil.setText(getString(R.string.menghitung, persen));
        binding.kemajuan.setProgress(persen);
    }

    private void tampilkanHasil(int jumlah, long milidetik) {
        binding.teksHasil.setText(getString(R.string.hasil, jumlah, milidetik / 1000.0));
        binding.kemajuan.setProgress(100);
    }

    private void aturTombol(boolean berjalan) {
        binding.tombolMacet.setEnabled(!berjalan);
        binding.tombolHitung.setEnabled(!berjalan);
        binding.tombolBatal.setEnabled(berjalan);
    }

    private int batasDipilih() {
        int id = binding.pilihanBatas.getCheckedRadioButtonId();
        if (id == R.id.satuJuta) {
            return 1_000_000;
        }
        return id == R.id.sepuluhJuta ? 10_000_000 : 50_000_000;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        mainHandler.removeCallbacksAndMessages(null);
        executor.shutdownNow();
    }
}
