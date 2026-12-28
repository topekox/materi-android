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

import com.google.android.material.snackbar.Snackbar;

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
        binding.tarikSegarkan.setOnRefreshListener(viewModel::muat);
        binding.tombolCobaLagi.setOnClickListener(v -> viewModel.muat());

        viewModel.keadaan().observe(this, this::tampilkan);
        viewModel.gagalMenyegarkan().observe(this, this::tampilkanGagalMenyegarkan);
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

    private void tampilkan(KeadaanDaftar keadaan) {
        boolean memuat = false;
        String pesan = null;
        if (keadaan instanceof KeadaanDaftar.Memuat) {
            memuat = true;
        } else if (keadaan instanceof KeadaanDaftar.Gagal gagal) {
            pesan = gagal.pesan().tulis(this);
        } else if (keadaan instanceof KeadaanDaftar.Berhasil berhasil) {
            memuat = berhasil.menyegarkan();
            adapter.submitList(berhasil.daftar());
            pesan = berhasil.daftar().isEmpty() ? getString(R.string.kosong) : null;
        }
        binding.tarikSegarkan.setRefreshing(memuat);
        binding.teksPesan.setText(pesan);
        binding.panelPesan.setVisibility(pesan != null ? View.VISIBLE : View.GONE);
        binding.tombolCobaLagi.setVisibility(
                keadaan instanceof KeadaanDaftar.Gagal ? View.VISIBLE : View.GONE);
    }

    private void tampilkanGagalMenyegarkan(Pesan pesan) {
        if (pesan != null) {
            Snackbar.make(binding.getRoot(), pesan.tulis(this), Snackbar.LENGTH_LONG)
                    .setAction(R.string.coba_lagi, v -> viewModel.muat())
                    .show();
            viewModel.pesanSudahTampil();
        }
    }
}
