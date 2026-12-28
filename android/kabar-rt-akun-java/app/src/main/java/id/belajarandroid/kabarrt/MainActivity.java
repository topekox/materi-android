package id.belajarandroid.kabarrt;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import id.belajarandroid.kabarrt.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AkunRepository akun = Layanan.akun();
        if (akun.pengguna().getValue() == null) {
            bukaLayarMasuk();
            return;
        }
        WindowCompat.enableEdgeToEdge(getWindow());
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets batas = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(batas.left, batas.top, batas.right, batas.bottom);
            return insets;
        });

        binding.tombolKeluar.setOnClickListener(v -> akun.keluar());
        akun.pengguna().observe(this, this::tampilkan);
    }

    private void tampilkan(Pengguna pengguna) {
        if (pengguna == null) {
            bukaLayarMasuk();
            return;
        }
        binding.teksSapaan.setText(getString(R.string.halo, pengguna.nama()));
        binding.teksEmail.setText(pengguna.email());
    }

    private void bukaLayarMasuk() {
        startActivity(new Intent(this, MasukActivity.class));
        finish();
    }
}
