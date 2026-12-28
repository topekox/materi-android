package id.belajarandroid.stokwarung;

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

import java.util.List;

import id.belajarandroid.stokwarung.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity implements BarangAdapter.Aksi, DialogBarang.Hasil {

    private ActivityMainBinding binding;
    private StokViewModel viewModel;
    private BarangAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets batas = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout()
                            | WindowInsetsCompat.Type.ime());
            v.setPadding(batas.left, batas.top, batas.right, batas.bottom);
            return insets;
        });

        viewModel = new ViewModelProvider(this).get(StokViewModel.class);
        adapter = new BarangAdapter(this);
        binding.daftarBarang.setAdapter(adapter);
        binding.bilahAtas.setOnMenuItemClickListener(this::saatMenuDipilih);
        binding.isianCari.addTextChangedListener(new PengamatTeks(viewModel::cari));

        viewModel.daftar().observe(this, this::tampilkanDaftar);
        viewModel.nilaiStok().observe(this, nilai -> binding.teksNilai.setText(
                getString(R.string.nilai_stok, Rupiah.tulis(nilai))));
    }

    private boolean saatMenuDipilih(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.menuTambah) {
            DialogBarang.tampilkan(this, null, this);
        } else if (id == R.id.menuContoh) {
            viewModel.isiContoh();
        } else {
            return false;
        }
        return true;
    }

    private void tampilkanDaftar(List<Barang> daftar) {
        adapter.submitList(daftar);
        binding.teksKosong.setVisibility(daftar.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void ubahStok(Barang barang, int selisih) {
        viewModel.ubahStok(barang, selisih);
    }

    @Override
    public void sunting(Barang barang) {
        DialogBarang.tampilkan(this, barang, this);
    }

    @Override
    public void simpan(Barang barang) {
        viewModel.simpan(barang);
    }

    @Override
    public void hapus(Barang barang) {
        viewModel.hapus(barang);
        Snackbar.make(binding.getRoot(), getString(R.string.terhapus, barang.nama()),
                        Snackbar.LENGTH_LONG)
                .setAction(R.string.urungkan, v -> viewModel.kembalikan(barang))
                .show();
    }
}
