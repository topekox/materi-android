package id.belajarandroid.kabarrt;

import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import id.belajarandroid.kabarrt.databinding.ActivityMainBinding;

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

        KoneksiViewModel viewModel = new ViewModelProvider(this).get(KoneksiViewModel.class);
        binding.teksProyek.setText(KoneksiFirebase.idProyek());
        binding.tombolPeriksa.setOnClickListener(v -> viewModel.periksa());
        viewModel.keadaan().observe(this, this::tampilkan);
    }

    private void tampilkan(KoneksiViewModel.Keadaan keadaan) {
        boolean memeriksa = keadaan == KoneksiViewModel.Keadaan.MEMERIKSA;
        binding.tandaSibuk.setVisibility(memeriksa ? View.VISIBLE : View.INVISIBLE);
        binding.tombolPeriksa.setEnabled(!memeriksa);
        binding.teksKeadaan.setText(switch (keadaan) {
            case BELUM -> R.string.belum_diperiksa;
            case MEMERIKSA -> R.string.memeriksa;
            case TERHUBUNG -> R.string.terhubung;
            case GAGAL -> R.string.tidak_terhubung;
        });
    }
}
