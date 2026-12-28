package id.belajarandroid.pinjambukujava;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.textfield.TextInputLayout;

import id.belajarandroid.pinjambukujava.databinding.ActivityMainBinding;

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
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout() | WindowInsetsCompat.Type.ime());
            v.setPadding(batas.left, batas.top, batas.right, batas.bottom);
            return insets;
        });

        hapusErrorSaatDiketik(binding.kolomNama);
        hapusErrorSaatDiketik(binding.kolomNomor);

        binding.centangSetuju.setOnCheckedChangeListener((v, dicentang) ->
                binding.tombolPinjam.setEnabled(dicentang));
        binding.tombolPinjam.setOnClickListener(v -> pinjam());
    }

    private void pinjam() {
        String nama = teks(binding.kolomNama);
        String nomor = teks(binding.kolomNomor);

        boolean namaBenar = FormPinjam.namaBenar(nama);
        boolean nomorBenar = FormPinjam.nomorBenar(nomor);
        binding.kolomNama.setError(namaBenar ? null : getString(R.string.nama_salah));
        binding.kolomNomor.setError(nomorBenar ? null : getString(R.string.nomor_salah));
        if (!namaBenar) {
            binding.isianNama.requestFocus();
            return;
        }
        if (!nomorBenar) {
            binding.isianNomor.requestFocus();
            return;
        }

        int pengingat = binding.sakelarIngatkan.isChecked() ? R.string.dengan_pengingat : R.string.tanpa_pengingat;
        binding.teksHasil.setText(getString(
                R.string.hasil, nama.trim(), lamaPinjam(), getString(pengingat)));
    }

    private int lamaPinjam() {
        int id = binding.pilihanLama.getCheckedRadioButtonId();
        if (id == R.id.tigaHari) return 3;
        if (id == R.id.empatBelasHari) return 14;
        return 7;
    }

    private static String teks(TextInputLayout kolom) {
        return kolom.getEditText().getText().toString();
    }

    private static void hapusErrorSaatDiketik(TextInputLayout kolom) {
        kolom.getEditText().addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                kolom.setError(null);
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }
}
