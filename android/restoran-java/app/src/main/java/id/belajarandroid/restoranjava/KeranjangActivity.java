package id.belajarandroid.restoranjava;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.List;

import dagger.hilt.android.AndroidEntryPoint;
import id.belajarandroid.restoranjava.databinding.ActivityKeranjangBinding;
import id.belajarandroid.restoranjava.databinding.DialogCatatanBinding;

@AndroidEntryPoint
public class KeranjangActivity extends AppCompatActivity {

    private ActivityKeranjangBinding binding;
    private KeranjangViewModel viewModel;
    private KeranjangAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        binding = ActivityKeranjangBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        JarakTepi.pasang(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(KeranjangViewModel.class);
        adapter = new KeranjangAdapter(viewModel::ubahJumlah, this::tulisCatatan);
        binding.daftar.setAdapter(adapter);
        binding.daftar.setItemAnimator(null);
        binding.bilahAtas.setNavigationOnClickListener(v -> finish());
        binding.isianMeja.addTextChangedListener(new PengamatTeks(teks -> perbarui()));
        binding.tombolPesan.setOnClickListener(v -> viewModel.pesan(meja()));

        viewModel.isi().observe(this, isi -> {
            adapter.submitList(isi);
            perbarui();
        });
        viewModel.pengiriman().observe(this, kunci -> perbarui());
        viewModel.mengirim().observe(this, mengirim -> perbarui());
        viewModel.masalah().observe(this, masalah -> perbarui());
        viewModel.pesananBaru().observe(this, id -> {
            startActivity(new Intent(this, PesananActivity.class)
                    .putExtra(PesananViewModel.ID_PESANAN, id));
            finish();
        });
    }

    /** Semua yang tampil dihitung ulang dari keadaan terbaru, supaya tidak ada yang tertinggal. */
    private void perbarui() {
        List<BarisMenu> isi = viewModel.isi().getValue();
        if (isi == null) {
            return; // Database belum selesai dibaca.
        }
        Pengiriman kunci = viewModel.pengiriman().getValue();
        boolean terkunci = kunci != null;
        boolean mengirim = Boolean.TRUE.equals(viewModel.mengirim().getValue());
        boolean adaYangHabis = false;
        long total = 0;
        for (BarisMenu baris : isi) {
            total += baris.subtotal();
            adaYangHabis |= !baris.hidangan().tersedia();
        }

        adapter.kunci(terkunci);
        binding.teksKosong.setVisibility(isi.isEmpty() ? View.VISIBLE : View.GONE);
        binding.teksTotal.setText(getString(R.string.total, Rupiah.tulis(total)));
        binding.wadahMeja.setEnabled(!terkunci);
        binding.wadahMeja.setHelperText(terkunci
                ? getString(R.string.meja_terkunci, kunci.meja())
                : getString(R.string.nomor_meja_contoh, KeranjangViewModel.JUMLAH_MEJA));

        Pesan masalah = viewModel.masalah().getValue();
        binding.teksMasalah.setText(terkunci && !mengirim ? getString(R.string.belum_pasti)
                : masalah != null ? masalah.tulis(this) : "");
        binding.teksMasalah.setVisibility(
                binding.teksMasalah.length() == 0 ? View.GONE : View.VISIBLE);

        binding.tombolPesan.setText(mengirim ? R.string.mengirim
                : terkunci ? R.string.kirim_ulang : R.string.pesan);
        // Kirim ulang selalu boleh, karena pesanannya mungkin sudah diterima server.
        binding.tombolPesan.setEnabled(!mengirim && !isi.isEmpty()
                && (terkunci || (!adaYangHabis && KeranjangViewModel.mejaSah(meja()))));
    }

    /** Mengembalikan 0 kalau belum diisi. Isiannya hanya menerima dua angka. */
    private int meja() {
        String teks = binding.isianMeja.getText().toString();
        return teks.isEmpty() ? 0 : Integer.parseInt(teks);
    }

    private void tulisCatatan(BarisMenu baris) {
        DialogCatatanBinding isi = DialogCatatanBinding.inflate(getLayoutInflater());
        isi.isianCatatan.setText(baris.catatan());
        new MaterialAlertDialogBuilder(this)
                .setTitle(baris.hidangan().nama())
                .setView(isi.getRoot())
                .setPositiveButton(R.string.simpan, (d, tombol) -> viewModel.ubahCatatan(
                        baris.hidangan().id(), isi.isianCatatan.getText().toString()))
                .setNegativeButton(R.string.batal, null)
                .show();
    }
}
