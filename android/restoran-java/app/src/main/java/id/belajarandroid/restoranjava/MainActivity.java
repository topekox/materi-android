package id.belajarandroid.restoranjava;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.chip.Chip;

import java.util.List;

import dagger.hilt.android.AndroidEntryPoint;
import id.belajarandroid.restoranjava.databinding.ActivityMainBinding;

@AndroidEntryPoint
public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private MenuViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        JarakTepi.pasang(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(MenuViewModel.class);
        MenuAdapter adapter = new MenuAdapter(viewModel::ubahJumlah);
        binding.daftar.setAdapter(adapter);
        binding.daftar.setItemAnimator(null); // Supaya gambar tidak berkedip saat jumlahnya berubah.
        binding.tarikSegarkan.setOnRefreshListener(viewModel::segarkan);
        binding.tombolKeranjang.setOnClickListener(v ->
                startActivity(new Intent(this, KeranjangActivity.class)));
        binding.bilahAtas.setOnMenuItemClickListener(item -> {
            startActivity(new Intent(this, RiwayatActivity.class));
            return true;
        });

        viewModel.menu().observe(this, adapter::submitList);
        viewModel.kategori().observe(this, this::buatPilihan);
        viewModel.keranjang().observe(this, this::tampilkanKeranjang);
        viewModel.pengiriman().observe(this, kunci -> adapter.kunci(kunci != null));
        viewModel.memuat().observe(this, binding.tarikSegarkan::setRefreshing);
        viewModel.masalah().observe(this, pesan -> {
            binding.teksMasalah.setVisibility(pesan == null ? View.GONE : View.VISIBLE);
            binding.teksMasalah.setText(pesan == null ? "" : pesan.tulis(this));
        });
    }

    /** Kategorinya ditentukan server, jadi tombolnya dibuat dari kode. */
    private void buatPilihan(List<String> kategori) {
        binding.pilihan.removeAllViews();
        tambahPilihan("", getString(R.string.semua));
        for (String nama : kategori) {
            tambahPilihan(nama, nama);
        }
    }

    private void tambahPilihan(String kategori, String tulisan) {
        Chip chip = (Chip) getLayoutInflater().inflate(
                R.layout.chip_kategori, binding.pilihan, false);
        chip.setId(View.generateViewId());
        chip.setText(tulisan);
        binding.pilihan.addView(chip);
        chip.setChecked(kategori.equals(viewModel.dipilih()));
        chip.setOnClickListener(v -> viewModel.pilih(kategori));
    }

    private void tampilkanKeranjang(List<BarisMenu> isi) {
        int jumlah = 0;
        long total = 0;
        for (BarisMenu baris : isi) {
            jumlah += baris.jumlah();
            total += baris.subtotal();
        }
        binding.tombolKeranjang.setVisibility(isi.isEmpty() ? View.GONE : View.VISIBLE);
        binding.tombolKeranjang.setText(
                getString(R.string.lihat_keranjang, jumlah, Rupiah.tulis(total)));
    }
}
