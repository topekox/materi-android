package id.belajarandroid.minumair;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import id.belajarandroid.minumair.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private CatatanMinum catatan;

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

        catatan = new CatatanMinum(this);
        binding.isianNama.setText(catatan.nama());
        binding.isianNama.addTextChangedListener(new PengamatNama());
        binding.geserTarget.setValue(catatan.target());
        binding.geserTarget.addOnChangeListener((slider, nilai, dariPengguna) -> {
            catatan.simpanTarget((int) nilai);
            tampilkan();
        });
        binding.tombolTambah.setOnClickListener(v -> ubahGelas(1));
        binding.tombolKurang.setOnClickListener(v -> ubahGelas(-1));
        binding.tombolHapus.setOnClickListener(v -> hapusSemua());
    }

    /** Dipanggil setiap kali layar tampil lagi, karena harinya mungkin sudah berganti. */
    @Override
    protected void onStart() {
        super.onStart();
        tampilkan();
    }

    private void ubahGelas(int selisih) {
        String hariIni = hariIni();
        catatan.simpanGelas(hariIni, catatan.gelas(hariIni) + selisih);
        tampilkan();
    }

    /** Dihapus paling akhir, karena mengosongkan kolom juga memicu penyimpanan. */
    private void hapusSemua() {
        binding.isianNama.setText("");
        binding.geserTarget.setValue(CatatanMinum.TARGET_AWAL);
        catatan.hapusSemua();
        tampilkan();
    }

    private void tampilkan() {
        int gelas = catatan.gelas(hariIni());
        int target = catatan.target();
        String nama = catatan.nama().trim();
        binding.teksSapaan.setText(nama.isEmpty()
                ? getString(R.string.sapaan_umum) : getString(R.string.sapaan, nama));
        binding.teksGelas.setText(getString(R.string.gelas, gelas, target));
        binding.kemajuan.setMax(target);
        binding.kemajuan.setProgress(Math.min(gelas, target));
        binding.teksTarget.setText(getString(R.string.target, target));
        binding.tombolKurang.setEnabled(gelas > 0);
    }

    private static String hariIni() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(new Date());
    }

    private class PengamatNama implements TextWatcher {

        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {
        }

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {
            catatan.simpanNama(s.toString());
            tampilkan();
        }

        @Override
        public void afterTextChanged(Editable s) {
        }
    }
}
