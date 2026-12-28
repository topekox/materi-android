package id.belajarandroid.jurnal;

import android.net.Uri;
import android.os.Bundle;
import android.view.MenuItem;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import id.belajarandroid.jurnal.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private JurnalViewModel viewModel;

    private final ActivityResultLauncher<String> pembuatFile = registerForActivityResult(
            new ActivityResultContracts.CreateDocument("text/plain"), this::saatTujuanDipilih);

    private final ActivityResultLauncher<String[]> pembukaFile = registerForActivityResult(
            new ActivityResultContracts.OpenDocument(), this::saatFileDipilih);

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

        viewModel = new ViewModelProvider(this).get(JurnalViewModel.class);
        viewModel.isi().observe(this, this::tampilkanIsi);
        viewModel.pesan().observe(this, this::tampilkanPesan);
        binding.bilahAtas.setOnMenuItemClickListener(this::saatMenuDipilih);
    }

    /** Dipanggil saat layar ditinggalkan, termasuk lewat tombol Home. */
    @Override
    protected void onStop() {
        super.onStop();
        if (viewModel.isi().getValue() != null) {
            viewModel.simpan(teks());
        }
    }

    private boolean saatMenuDipilih(MenuItem item) {
        if (item.getItemId() == R.id.menuEkspor) {
            pembuatFile.launch("jurnal.txt");
        } else if (item.getItemId() == R.id.menuImpor) {
            tanyaImpor();
        } else {
            return false;
        }
        return true;
    }

    private void tanyaImpor() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.impor)
                .setMessage(R.string.impor_penjelasan)
                .setPositiveButton(R.string.pilih_file, (d, tombol) ->
                        pembukaFile.launch(new String[]{"text/plain"}))
                .setNegativeButton(R.string.batal, null)
                .show();
    }

    /** Uri-nya null kalau pengguna menekan tombol kembali. */
    private void saatTujuanDipilih(Uri uri) {
        if (uri != null) {
            viewModel.ekspor(uri, teks());
        }
    }

    private void saatFileDipilih(Uri uri) {
        if (uri != null) {
            viewModel.impor(uri);
        }
    }

    private void tampilkanIsi(String isi) {
        binding.isianJurnal.setEnabled(true);
        if (!isi.equals(teks())) {
            binding.isianJurnal.setText(isi);
        }
    }

    private void tampilkanPesan(Integer pesan) {
        if (pesan != null) {
            Snackbar.make(binding.getRoot(), pesan, Snackbar.LENGTH_LONG).show();
            viewModel.pesanSudahTampil();
        }
    }

    private String teks() {
        return binding.isianJurnal.getText().toString();
    }
}
