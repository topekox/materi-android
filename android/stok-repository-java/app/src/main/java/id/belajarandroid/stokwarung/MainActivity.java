package id.belajarandroid.stokwarung;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import java.util.List;
import java.util.stream.Collectors;

import dagger.hilt.android.AndroidEntryPoint;
import id.belajarandroid.stokwarung.databinding.ActivityMainBinding;

@AndroidEntryPoint
public class MainActivity extends AppCompatActivity implements BarangAdapter.Aksi, DialogBarang.Hasil {

    private ActivityMainBinding binding;
    private StokViewModel viewModel;
    private BarangAdapter adapter;
    private List<KategoriJumlah> kategori = List.of();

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
        viewModel.kategori().observe(this, daftar -> kategori = daftar);
        viewModel.urutan().observe(this, urutan -> binding.bilahAtas.getMenu()
                .findItem(urutan == Urutan.NAMA ? R.id.urutNama : R.id.urutStok)
                .setChecked(true));
    }

    private boolean saatMenuDipilih(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.menuTambah) {
            tampilkanFormulir(null);
        } else if (id == R.id.menuContoh) {
            viewModel.isiContoh();
        } else if (id == R.id.menuKategori) {
            tampilkanKategori();
        } else if (id == R.id.urutNama) {
            viewModel.gantiUrutan(Urutan.NAMA);
        } else if (id == R.id.urutStok) {
            viewModel.gantiUrutan(Urutan.STOK);
        } else {
            return false;
        }
        return true;
    }

    private void tampilkanDaftar(List<BarangLengkap> daftar) {
        adapter.submitList(daftar);
        binding.teksKosong.setVisibility(daftar.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void ubahStok(BarangLengkap lengkap, int selisih) {
        viewModel.ubahStok(lengkap.barang(), selisih);
    }

    @Override
    public void sunting(BarangLengkap lengkap) {
        tampilkanFormulir(lengkap);
    }

    @Override
    public void simpan(Barang barang, String kategori) {
        viewModel.simpan(barang, kategori);
    }

    @Override
    public void hapus(Barang barang) {
        viewModel.hapus(barang);
        Snackbar.make(binding.getRoot(), getString(R.string.terhapus, barang.nama()),
                        Snackbar.LENGTH_LONG)
                .setAction(R.string.urungkan, v -> viewModel.kembalikan(barang))
                .show();
    }

    private void tampilkanFormulir(BarangLengkap lengkap) {
        List<String> saran = kategori.stream().map(KategoriJumlah::nama)
                .collect(Collectors.toList());
        DialogBarang.tampilkan(this, lengkap, saran, this);
    }

    private void tampilkanKategori() {
        List<KategoriJumlah> daftar = kategori;
        MaterialAlertDialogBuilder pembuat = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.kategori)
                .setNegativeButton(R.string.tutup, null);
        if (daftar.isEmpty()) {
            pembuat.setMessage(R.string.kategori_kosong);
        } else {
            String[] baris = daftar.stream()
                    .map(k -> getString(R.string.kategori_jumlah, k.nama(), k.jumlah()))
                    .toArray(String[]::new);
            pembuat.setItems(baris, (d, posisi) -> tanyaHapusKategori(daftar.get(posisi)));
        }
        pembuat.show();
    }

    private void tanyaHapusKategori(@NonNull KategoriJumlah dipilih) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(getString(R.string.hapus_kategori, dipilih.nama()))
                .setMessage(R.string.hapus_kategori_penjelasan)
                .setPositiveButton(R.string.hapus, (d, tombol) ->
                        viewModel.hapusKategori(dipilih.id()))
                .setNegativeButton(R.string.batal, null)
                .show();
    }
}
