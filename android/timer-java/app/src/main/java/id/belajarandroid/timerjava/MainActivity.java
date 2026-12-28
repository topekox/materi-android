package id.belajarandroid.timerjava;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable pemantau = this::pantau;

    private TextView teksSisa;
    private Button tombol;

    /** Timer tetap berjalan walaupun izinnya ditolak. Hanya notifikasinya yang tidak terlihat. */
    private final ActivityResultLauncher<String> pemintaIzin = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(),
            diizinkan -> {
                findViewById(R.id.teksTanpaIzin).setVisibility(diizinkan ? View.GONE : View.VISIBLE);
                mulai();
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Notifikasi.buatChannel(this);
        teksSisa = findViewById(R.id.teksSisa);
        tombol = findViewById(R.id.tombol);
    }

    @Override
    protected void onStart() {
        super.onStart();
        pantau();
    }

    @Override
    protected void onStop() {
        super.onStop();
        handler.removeCallbacks(pemantau);
    }

    /** Membaca sisa waktu dari service selama layar terlihat. */
    private void pantau() {
        int sisa = TimerService.sisaDetik();
        if (sisa > 0) {
            teksSisa.setText(getString(R.string.sisa, sisa));
            tombol.setText(R.string.batal);
            tombol.setOnClickListener(v -> stopService(new Intent(this, TimerService.class)));
        } else {
            teksSisa.setText(R.string.siap_menyeduh);
            tombol.setText(R.string.mulai);
            tombol.setOnClickListener(v -> mintaIzinLaluMulai());
        }
        handler.postDelayed(pemantau, 250);
    }

    private void mintaIzinLaluMulai() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            pemintaIzin.launch(Manifest.permission.POST_NOTIFICATIONS);
        } else {
            mulai();
        }
    }

    private void mulai() {
        ContextCompat.startForegroundService(this, new Intent(this, TimerService.class));
    }
}
