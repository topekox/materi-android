package id.belajarandroid.kebun;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import dagger.hilt.android.AndroidEntryPoint;
import id.belajarandroid.kebun.databinding.ActivityFormulirBinding;

/** Menambah tanaman, atau mengubahnya kalau dibuka lewat untuk(...). */
@AndroidEntryPoint
public class FormulirActivity extends AppCompatActivity {

    private static final String KUNCI_ID = "id";
    private static final String KUNCI_NAMA = "nama";
    private static final String KUNCI_SIRAM = "jarakSiram";
    private static final String KUNCI_CATATAN = "catatan";

    private ActivityFormulirBinding binding;
    private FormulirViewModel viewModel;
    private long id;

    static Intent untuk(Context context, Tanaman tanaman) {
        return new Intent(context, FormulirActivity.class)
                .putExtra(KUNCI_ID, tanaman.id())
                .putExtra(KUNCI_NAMA, tanaman.nama())
                .putExtra(KUNCI_SIRAM, tanaman.jarakSiram())
                .putExtra(KUNCI_CATATAN, tanaman.catatan());
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        binding = ActivityFormulirBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets batas = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout()
                            | WindowInsetsCompat.Type.ime());
            v.setPadding(batas.left, batas.top, batas.right, batas.bottom);
            return insets;
        });

        id = getIntent().getLongExtra(KUNCI_ID, 0);
        if (id != 0 && savedInstanceState == null) {
            isiKolom(getIntent());
        }
        binding.bilahAtas.setTitle(id == 0 ? R.string.tambah : R.string.ubah);
        binding.bilahAtas.setNavigationOnClickListener(v -> finish());
        binding.tombolHapus.setVisibility(id == 0 ? View.GONE : View.VISIBLE);
        binding.tombolSimpan.setOnClickListener(v -> viewModel.simpan(id, bacaKolom()));
        binding.tombolHapus.setOnClickListener(v -> tanyaHapus());

        viewModel = new ViewModelProvider(this).get(FormulirViewModel.class);
        viewModel.sibuk().observe(this, this::tampilkanSibuk);
        viewModel.galat().observe(this, this::tampilkanGalat);
        viewModel.selesai().observe(this, selesai -> {
            if (selesai) {
                finish();
            }
        });
    }

    private void isiKolom(Intent asal) {
        binding.isianNama.setText(asal.getStringExtra(KUNCI_NAMA));
        binding.isianSiram.setText(String.valueOf(asal.getIntExtra(KUNCI_SIRAM, 1)));
        binding.isianCatatan.setText(asal.getStringExtra(KUNCI_CATATAN));
    }

    /** Kolom angka yang kosong dikirim sebagai 0, lalu ditolak server dengan pesan yang jelas. */
    private TanamanKiriman bacaKolom() {
        String siram = teks(binding.isianSiram);
        return new TanamanKiriman(
                teks(binding.isianNama),
                siram.isEmpty() ? 0 : Integer.parseInt(siram),
                teks(binding.isianCatatan));
    }

    private void tampilkanSibuk(boolean sibuk) {
        binding.tandaSibuk.setVisibility(sibuk ? View.VISIBLE : View.INVISIBLE);
        binding.tombolSimpan.setEnabled(!sibuk);
        binding.tombolHapus.setEnabled(!sibuk);
    }

    private void tampilkanGalat(Pesan pesan) {
        binding.teksGalat.setVisibility(pesan == null ? View.GONE : View.VISIBLE);
        binding.teksGalat.setText(pesan == null ? null : pesan.tulis(this));
    }

    private void tanyaHapus() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(getString(R.string.hapus_judul, getIntent().getStringExtra(KUNCI_NAMA)))
                .setMessage(R.string.hapus_penjelasan)
                .setPositiveButton(R.string.hapus, (d, tombol) -> viewModel.hapus(id))
                .setNegativeButton(R.string.batal, null)
                .show();
    }

    private static String teks(EditText isian) {
        return isian.getText().toString().trim();
    }
}
