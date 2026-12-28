package id.belajarandroid.kebun;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import java.util.List;

import id.belajarandroid.kebun.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private KebunViewModel viewModel;
    private TanamanAdapter adapter;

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

        viewModel = new ViewModelProvider(this).get(KebunViewModel.class);
        adapter = new TanamanAdapter(this::bukaFormulir);
        binding.daftarTanaman.setAdapter(adapter);
        binding.bilahAtas.setOnMenuItemClickListener(this::saatMenuDipilih);

        viewModel.daftar().observe(this, daftar -> tampilkan());
        viewModel.gagal().observe(this, gagal -> tampilkan());
        viewModel.memuat().observe(this, memuat -> binding.tandaMemuat.setVisibility(
                memuat ? View.VISIBLE : View.INVISIBLE));
    }

    /** Dimuat setiap kali layar tampil, jadi perubahan dari formulir langsung terlihat. */
    @Override
    protected void onStart() {
        super.onStart();
        viewModel.muat();
    }

    private boolean saatMenuDipilih(MenuItem item) {
        if (item.getItemId() == R.id.menuMuat) {
            viewModel.muat();
        } else if (item.getItemId() == R.id.menuTambah) {
            startActivity(new Intent(this, FormulirActivity.class));
        } else {
            return false;
        }
        return true;
    }

    private void bukaFormulir(Tanaman tanaman) {
        startActivity(FormulirActivity.untuk(this, tanaman));
    }

    private void tampilkan() {
        List<Tanaman> daftar = viewModel.daftar().getValue();
        boolean gagal = Boolean.TRUE.equals(viewModel.gagal().getValue());
        if (daftar != null) {
            adapter.submitList(daftar);
        }
        boolean kosong = daftar != null && daftar.isEmpty();
        binding.teksPesan.setText(gagal ? R.string.gagal_memuat : R.string.kosong);
        binding.teksPesan.setVisibility(gagal || kosong ? View.VISIBLE : View.GONE);
        binding.daftarTanaman.setVisibility(gagal ? View.GONE : View.VISIBLE);
    }
}
