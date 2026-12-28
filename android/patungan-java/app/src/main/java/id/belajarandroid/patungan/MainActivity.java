package id.belajarandroid.patungan;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.SavedStateHandleSupport;
import androidx.lifecycle.ViewModelProvider;
import androidx.lifecycle.viewmodel.ViewModelInitializer;

import com.google.android.material.snackbar.Snackbar;

import id.belajarandroid.patungan.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private PatunganViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets batas = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout() | WindowInsetsCompat.Type.ime());
            v.setPadding(batas.left, batas.top, batas.right, batas.bottom);
            return insets;
        });

        viewModel = new ViewModelProvider(this, ViewModelProvider.Factory.from(
                new ViewModelInitializer<>(PatunganViewModel.class, extras -> new PatunganViewModel(
                        SavedStateHandleSupport.createSavedStateHandle(extras),
                        new RiwayatPreferensi(this),
                        System::currentTimeMillis))))
                .get(PatunganViewModel.class);
        viewModel.keadaan().observe(this, this::tampilkan);

        binding.isianTagihan.addTextChangedListener(new PengamatTagihan());
        binding.pilihanLayanan.addOnButtonCheckedListener((grup, id, dipilih) -> kirimIsian());
        binding.sakelarBulatkan.setOnCheckedChangeListener((sakelar, nyala) -> kirimIsian());
        binding.tombolTambah.setOnClickListener(v -> viewModel.ubahOrang(1));
        binding.tombolKurang.setOnClickListener(v -> viewModel.ubahOrang(-1));
        binding.tombolSimpan.setOnClickListener(v -> simpan());
        binding.tombolBagikan.setOnClickListener(v -> bagikan());
        binding.bilahAtas.setOnMenuItemClickListener(item -> {
            startActivity(new Intent(this, RiwayatActivity.class));
            return true;
        });
    }

    /** Setelah layar dibuat ulang, isian baru dipulihkan Android sesudah onStart. */
    @Override
    protected void onResume() {
        super.onResume();
        kirimIsian();
    }

    private void kirimIsian() {
        viewModel.ubahIsian(teks(binding.isianTagihan.getText()), persenLayanan(),
                binding.sakelarBulatkan.isChecked());
    }

    private int persenLayanan() {
        int id = binding.pilihanLayanan.getCheckedButtonId();
        if (id == R.id.layanan5) {
            return 5;
        }
        return id == R.id.layanan10 ? 10 : 0;
    }

    private void tampilkan(KeadaanPatungan keadaan) {
        binding.teksOrang.setText(getString(R.string.jumlah_orang, keadaan.orang()));
        binding.tombolKurang.setEnabled(keadaan.orang() > PatunganViewModel.ORANG_MINIMAL);
        binding.tombolTambah.setEnabled(keadaan.orang() < PatunganViewModel.ORANG_MAKSIMAL);
        binding.wadahTagihan.setError(
                keadaan.kesalahan() == null ? null : getString(pesan(keadaan.kesalahan())));

        HasilPatungan hasil = keadaan.hasil();
        binding.kartuHasil.setVisibility(hasil == null ? View.GONE : View.VISIBLE);
        if (hasil != null) {
            binding.teksPerOrang.setText(Nominal.tulis(hasil.perOrang()));
            binding.teksTotal.setText(getString(R.string.total, Nominal.tulis(hasil.total())));
            binding.teksLebih.setText(getString(R.string.lebih, Nominal.tulis(hasil.lebih())));
            binding.teksLebih.setVisibility(hasil.lebih() == 0 ? View.GONE : View.VISIBLE);
        }
    }

    private static int pesan(KesalahanIsian kesalahan) {
        return switch (kesalahan) {
            case BUKAN_ANGKA -> R.string.salah_bukan_angka;
            case NOL -> R.string.salah_nol;
            case TERLALU_BESAR -> R.string.salah_terlalu_besar;
        };
    }

    private void simpan() {
        if (viewModel.simpan(namaAcara())) {
            Snackbar.make(binding.getRoot(), R.string.tersimpan, Snackbar.LENGTH_SHORT).show();
        }
    }

    private void bagikan() {
        HasilPatungan hasil = viewModel.keadaan().getValue().hasil();
        if (hasil == null) {
            return;
        }
        Intent kirim = new Intent(Intent.ACTION_SEND)
                .setType("text/plain")
                .putExtra(Intent.EXTRA_TEXT, getString(R.string.pesan_bagikan, namaAcara(),
                        Nominal.tulis(hasil.total()), hasil.orang(), Nominal.tulis(hasil.perOrang())));
        startActivity(Intent.createChooser(kirim, null));
    }

    private String namaAcara() {
        String acara = teks(binding.isianAcara.getText()).trim();
        return acara.isEmpty() ? getString(R.string.tanpa_nama) : acara;
    }

    private static String teks(CharSequence isi) {
        return isi == null ? "" : isi.toString();
    }

    private class PengamatTagihan implements TextWatcher {

        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {
        }

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {
        }

        @Override
        public void afterTextChanged(Editable s) {
            kirimIsian();
        }
    }
}
