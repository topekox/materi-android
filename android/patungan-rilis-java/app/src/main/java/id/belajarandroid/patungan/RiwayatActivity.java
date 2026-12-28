package id.belajarandroid.patungan;

import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.List;

import id.belajarandroid.patungan.databinding.ActivityRiwayatBinding;

public class RiwayatActivity extends AppCompatActivity {

    private ActivityRiwayatBinding binding;
    private RiwayatRepository riwayat;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        binding = ActivityRiwayatBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets batas = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(batas.left, batas.top, batas.right, batas.bottom);
            return insets;
        });

        riwayat = new RiwayatPreferensi(this);
        binding.bilahAtas.setNavigationOnClickListener(v -> finish());
        binding.bilahAtas.setOnMenuItemClickListener(item -> {
            tanyaHapus();
            return true;
        });
        tampilkan();
    }

    private void tampilkan() {
        List<Riwayat> daftar = riwayat.semua();
        binding.daftar.setAdapter(new RiwayatAdapter(daftar));
        binding.teksKosong.setVisibility(daftar.isEmpty() ? View.VISIBLE : View.GONE);
        binding.bilahAtas.getMenu().findItem(R.id.menuHapus).setVisible(!daftar.isEmpty());
    }

    private void tanyaHapus() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.tanya_hapus)
                .setMessage(R.string.tanya_hapus_isi)
                .setNegativeButton(R.string.batal, null)
                .setPositiveButton(R.string.hapus, (dialog, tombol) -> {
                    riwayat.hapusSemua();
                    tampilkan();
                })
                .show();
    }
}
