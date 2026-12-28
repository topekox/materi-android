package id.belajarandroid.daftarbacaan;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MenuItem;
import android.widget.Button;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;

import id.belajarandroid.daftarbacaan.databinding.ActivityMainBinding;
import id.belajarandroid.daftarbacaan.databinding.DialogTambahBinding;

public class MainActivity extends AppCompatActivity {

    private static final String KUNCI_DAFTAR = "daftar";
    private static final String KUNCI_URUT = "urut";

    private ActivityMainBinding binding;
    private ArrayList<String> daftar = new ArrayList<>();
    private boolean urut = false;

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

        if (savedInstanceState != null) {
            daftar = savedInstanceState.getStringArrayList(KUNCI_DAFTAR);
            urut = savedInstanceState.getBoolean(KUNCI_URUT);
        }
        binding.bilahAtas.setOnMenuItemClickListener(this::saatMenuDipilih);
        tampilkan();
    }

    private boolean saatMenuDipilih(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.menuTambah) {
            tanyaJudul();
        } else if (id == R.id.menuUrut) {
            urut = !urut;
            tampilkan();
        } else if (id == R.id.menuHapus) {
            tanyaHapus();
        } else {
            return false;
        }
        return true;
    }

    private void tampilkan() {
        List<String> tampil = new ArrayList<>(daftar);
        if (urut) {
            tampil.sort(String.CASE_INSENSITIVE_ORDER);
        }
        binding.teksDaftar.setText(daftar.isEmpty()
                ? getString(R.string.kosong)
                : String.join("\n", tampil));
        binding.bilahAtas.getMenu().findItem(R.id.menuUrut).setChecked(urut);
        binding.bilahAtas.getMenu().findItem(R.id.menuHapus).setEnabled(!daftar.isEmpty());
    }

    private void tambah(String judul) {
        daftar.add(judul);
        tampilkan();
    }

    private void tanyaJudul() {
        DialogTambahBinding isi = DialogTambahBinding.inflate(getLayoutInflater());
        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.tambah)
                .setView(isi.getRoot())
                .setPositiveButton(R.string.simpan, (d, tombol) ->
                        tambah(isi.isianJudul.getText().toString().trim()))
                .setNegativeButton(R.string.batal, null)
                .show();

        Button simpan = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        simpan.setEnabled(false);
        isi.isianJudul.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                simpan.setEnabled(!s.toString().trim().isEmpty());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void tanyaHapus() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.hapus_semua)
                .setMessage(R.string.tanya_hapus)
                .setPositiveButton(R.string.hapus, (d, tombol) -> hapusSemua())
                .setNegativeButton(R.string.batal, null)
                .show();
    }

    private void hapusSemua() {
        ArrayList<String> lama = daftar;
        daftar = new ArrayList<>();
        tampilkan();
        Snackbar.make(binding.getRoot(), R.string.terhapus, Snackbar.LENGTH_LONG)
                .setAction(R.string.urungkan, v -> {
                    // Buku yang ditambahkan sesudahnya tetap ada.
                    daftar.addAll(0, lama);
                    tampilkan();
                })
                .show();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putStringArrayList(KUNCI_DAFTAR, daftar);
        outState.putBoolean(KUNCI_URUT, urut);
    }
}
