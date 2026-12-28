package id.belajarandroid.hitungprima;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import dagger.hilt.android.AndroidEntryPoint;
import id.belajarandroid.hitungprima.databinding.ActivityMainBinding;

@AndroidEntryPoint
public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;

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

        HitungViewModel viewModel = new ViewModelProvider(this).get(HitungViewModel.class);
        viewModel.keadaan().observe(this, this::tampilkan);
        binding.tombolHitung.setOnClickListener(v -> viewModel.mulai(batasDipilih()));
        binding.tombolBatal.setOnClickListener(v -> viewModel.batalkan());
    }

    private void tampilkan(KeadaanHitung keadaan) {
        binding.teksHasil.setText(teksUntuk(keadaan));
        binding.kemajuan.setProgress(keadaan.persen());

        boolean berjalan = keadaan.status() == KeadaanHitung.Status.BERJALAN;
        binding.tombolHitung.setEnabled(!berjalan);
        binding.tombolBatal.setEnabled(berjalan);
    }

    private String teksUntuk(KeadaanHitung keadaan) {
        return switch (keadaan.status()) {
            case SIAP -> getString(R.string.siap);
            case BERJALAN -> getString(R.string.menghitung, keadaan.persen());
            case SELESAI -> getString(R.string.hasil,
                    keadaan.jumlah(), keadaan.milidetik() / 1000.0);
            case DIBATALKAN -> getString(R.string.dibatalkan);
        };
    }

    private int batasDipilih() {
        int id = binding.pilihanBatas.getCheckedRadioButtonId();
        if (id == R.id.satuJuta) {
            return 1_000_000;
        }
        return id == R.id.sepuluhJuta ? 10_000_000 : 50_000_000;
    }
}
