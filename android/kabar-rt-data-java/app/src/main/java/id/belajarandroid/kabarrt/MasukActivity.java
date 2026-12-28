package id.belajarandroid.kabarrt;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.textfield.TextInputLayout;

import id.belajarandroid.kabarrt.databinding.ActivityMasukBinding;

/** Untuk masuk dan mendaftar. Bedanya hanya kolom nama dan tulisan tombolnya. */
public class MasukActivity extends AppCompatActivity {

    private ActivityMasukBinding binding;
    private MasukViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        binding = ActivityMasukBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets batas = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout()
                            | WindowInsetsCompat.Type.ime());
            v.setPadding(batas.left, batas.top, batas.right, batas.bottom);
            return insets;
        });

        viewModel = new ViewModelProvider(this).get(MasukViewModel.class);
        binding.tombolKirim.setOnClickListener(v -> viewModel.kirim(
                teks(binding.isianNama).trim(),
                teks(binding.isianEmail).trim(),
                teks(binding.isianSandi)));
        binding.tombolLupa.setOnClickListener(v ->
                viewModel.lupaSandi(teks(binding.isianEmail).trim()));
        binding.tombolGanti.setOnClickListener(v -> viewModel.gantiMode());

        viewModel.pengguna().observe(this, this::bukaBeranda);
        viewModel.mendaftar().observe(this, this::tampilkanMode);
        viewModel.sibuk().observe(this, this::tampilkanSibuk);
        viewModel.kesalahan().observe(this, kesalahan -> {
            tandai(binding.kolomNama, kesalahan.nama());
            tandai(binding.kolomEmail, kesalahan.email());
            tandai(binding.kolomSandi, kesalahan.sandi());
        });
        viewModel.pesan().observe(this, pesan -> {
            binding.teksPesan.setVisibility(pesan == null ? View.GONE : View.VISIBLE);
            binding.teksPesan.setText(pesan == null ? null : getString(pesan));
        });
    }

    private void bukaBeranda(Pengguna pengguna) {
        if (pengguna != null) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
        }
    }

    private void tampilkanMode(boolean mendaftar) {
        binding.bilahAtas.setTitle(mendaftar ? R.string.daftar : R.string.masuk);
        binding.kolomNama.setVisibility(mendaftar ? View.VISIBLE : View.GONE);
        binding.tombolLupa.setVisibility(mendaftar ? View.GONE : View.VISIBLE);
        binding.tombolKirim.setText(mendaftar ? R.string.daftar : R.string.masuk);
        binding.tombolGanti.setText(mendaftar ? R.string.sudah_punya : R.string.belum_punya);
    }

    private void tampilkanSibuk(boolean sibuk) {
        binding.tandaSibuk.setVisibility(sibuk ? View.VISIBLE : View.INVISIBLE);
        binding.tombolKirim.setEnabled(!sibuk);
        binding.tombolLupa.setEnabled(!sibuk);
        binding.tombolGanti.setEnabled(!sibuk);
    }

    private void tandai(TextInputLayout kolom, Integer pesan) {
        kolom.setError(pesan == null ? null : getString(pesan));
    }

    private static String teks(EditText isian) {
        return isian.getText().toString();
    }
}
