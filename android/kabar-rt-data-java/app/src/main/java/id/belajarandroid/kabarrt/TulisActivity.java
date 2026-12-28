package id.belajarandroid.kabarrt;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import id.belajarandroid.kabarrt.databinding.ActivityTulisBinding;

public class TulisActivity extends AppCompatActivity {

    private ActivityTulisBinding binding;
    private TulisViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        binding = ActivityTulisBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets batas = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout()
                            | WindowInsetsCompat.Type.ime());
            v.setPadding(batas.left, batas.top, batas.right, batas.bottom);
            return insets;
        });

        viewModel = new ViewModelProvider(this).get(TulisViewModel.class);
        binding.bilahAtas.setNavigationOnClickListener(v -> finish());
        binding.tombolKirim.setOnClickListener(v -> viewModel.kirim(
                teks(binding.isianJudul), teks(binding.isianIsi)));

        viewModel.sibuk().observe(this, sibuk -> perbaruiTombol());
        viewModel.tersambung().observe(this, ya -> perbaruiTombol());
        viewModel.pesan().observe(this, pesan -> {
            binding.teksPesan.setVisibility(pesan == null ? View.GONE : View.VISIBLE);
            binding.teksPesan.setText(pesan == null ? null : getString(pesan));
        });
        viewModel.terkirim().observe(this, terkirim -> {
            if (terkirim) {
                finish();
            }
        });
    }

    private void perbaruiTombol() {
        boolean sibuk = Boolean.TRUE.equals(viewModel.sibuk().getValue());
        boolean tersambung = Boolean.TRUE.equals(viewModel.tersambung().getValue());
        binding.tandaSibuk.setVisibility(sibuk ? View.VISIBLE : View.INVISIBLE);
        binding.teksPutus.setVisibility(tersambung ? View.GONE : View.VISIBLE);
        binding.tombolKirim.setEnabled(tersambung && !sibuk);
    }

    private static String teks(EditText isian) {
        return isian.getText().toString().trim();
    }
}
