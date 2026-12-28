package id.belajarandroid.daftarbacaan;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;

import id.belajarandroid.daftarbacaan.databinding.ActivityMainBinding;
import id.belajarandroid.daftarbacaan.databinding.DialogTambahBinding;

public class MainActivity extends AppCompatActivity {

    private static final String KUNCI_ID = "id";
    private static final String KUNCI_JUDUL = "judul";
    private static final String KUNCI_SELESAI = "selesai";
    private static final String KUNCI_TERAKHIR = "idTerakhir";

    private ActivityMainBinding binding;
    private BukuAdapter adapter;
    private List<Buku> daftar = new ArrayList<>();
    private long idTerakhir = 0;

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
            pulihkan(savedInstanceState);
        }
        adapter = new BukuAdapter(this::gantiSelesai);
        binding.daftarBuku.setAdapter(adapter);
        new ItemTouchHelper(new GeserUntukMenghapus()).attachToRecyclerView(binding.daftarBuku);
        binding.bilahAtas.setOnMenuItemClickListener(this::saatMenuDipilih);
        tampilkan();
    }

    private boolean saatMenuDipilih(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.menuTambah) {
            tanyaJudul();
        } else if (id == R.id.menuContoh) {
            isiContoh();
        } else if (id == R.id.menuHapus) {
            hapusSemua();
        } else {
            return false;
        }
        return true;
    }

    /** Daftar yang dikirim selalu salinan baru, supaya bisa dibandingkan dengan yang lama. */
    private void tampilkan() {
        adapter.submitList(new ArrayList<>(daftar));
        binding.teksKosong.setVisibility(daftar.isEmpty() ? View.VISIBLE : View.GONE);
        binding.bilahAtas.getMenu().findItem(R.id.menuHapus).setEnabled(!daftar.isEmpty());
    }

    private void tambah(String judul) {
        daftar.add(new Buku(++idTerakhir, judul, false));
        tampilkan();
    }

    private void isiContoh() {
        for (int i = 1; i <= 50; i++) {
            daftar.add(new Buku(++idTerakhir, getString(R.string.buku_contoh, i), false));
        }
        tampilkan();
    }

    private void gantiSelesai(Buku buku) {
        daftar.replaceAll(b -> b.id() == buku.id() ? b.denganSelesai(!b.selesai()) : b);
        tampilkan();
    }

    private void hapus(Buku buku) {
        int posisi = daftar.indexOf(buku);
        daftar.remove(posisi);
        tampilkan();
        tawarkanUrungkan(R.string.satu_terhapus, () ->
                daftar.add(Math.min(posisi, daftar.size()), buku));
    }

    private void hapusSemua() {
        List<Buku> lama = daftar;
        daftar = new ArrayList<>();
        tampilkan();
        tawarkanUrungkan(R.string.terhapus, () -> daftar.addAll(0, lama));
    }

    /** Yang dikembalikan hanya buku yang dihapus, supaya perubahan sesudahnya tidak hilang. */
    private void tawarkanUrungkan(int pesan, Runnable kembalikan) {
        Snackbar.make(binding.getRoot(), pesan, Snackbar.LENGTH_LONG)
                .setAction(R.string.urungkan, v -> {
                    kembalikan.run();
                    tampilkan();
                })
                .show();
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

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        long[] id = new long[daftar.size()];
        String[] judul = new String[daftar.size()];
        boolean[] selesai = new boolean[daftar.size()];
        for (int i = 0; i < daftar.size(); i++) {
            Buku buku = daftar.get(i);
            id[i] = buku.id();
            judul[i] = buku.judul();
            selesai[i] = buku.selesai();
        }
        outState.putLongArray(KUNCI_ID, id);
        outState.putStringArray(KUNCI_JUDUL, judul);
        outState.putBooleanArray(KUNCI_SELESAI, selesai);
        outState.putLong(KUNCI_TERAKHIR, idTerakhir);
    }

    private void pulihkan(Bundle simpanan) {
        long[] id = simpanan.getLongArray(KUNCI_ID);
        String[] judul = simpanan.getStringArray(KUNCI_JUDUL);
        boolean[] selesai = simpanan.getBooleanArray(KUNCI_SELESAI);
        idTerakhir = simpanan.getLong(KUNCI_TERAKHIR);
        for (int i = 0; i < id.length; i++) {
            daftar.add(new Buku(id[i], judul[i], selesai[i]));
        }
    }

    private class GeserUntukMenghapus extends ItemTouchHelper.SimpleCallback {

        GeserUntukMenghapus() {
            super(0, ItemTouchHelper.START | ItemTouchHelper.END);
        }

        @Override
        public boolean onMove(@NonNull RecyclerView daftar, @NonNull RecyclerView.ViewHolder asal,
                @NonNull RecyclerView.ViewHolder tujuan) {
            return false;
        }

        @Override
        public void onSwiped(@NonNull RecyclerView.ViewHolder pemegang, int arah) {
            hapus(adapter.ambil(pemegang.getBindingAdapterPosition()));
        }
    }
}
