package id.belajarandroid.kabarrt;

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
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import id.belajarandroid.kabarrt.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private KabarViewModel viewModel;
    private KabarAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        viewModel = new ViewModelProvider(this).get(KabarViewModel.class);
        Pengguna pengguna = viewModel.pengguna().getValue();
        if (pengguna == null) {
            bukaLayarMasuk();
            return;
        }
        WindowCompat.enableEdgeToEdge(getWindow());
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets batas = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            v.setPadding(batas.left, batas.top, batas.right, batas.bottom);
            return insets;
        });

        adapter = new KabarAdapter(pengguna.id(), this::tanyaHapus);
        binding.daftarKabar.setAdapter(adapter);
        adapter.registerAdapterDataObserver(new RecyclerView.AdapterDataObserver() {
            @Override
            public void onItemRangeInserted(int mulai, int jumlah) {
                // Tanpa ini, kabar baru tersembunyi di atas layar.
                if (mulai == 0 && !binding.daftarKabar.canScrollVertically(-1)) {
                    binding.daftarKabar.scrollToPosition(0);
                }
            }
        });
        binding.bilahAtas.setOnMenuItemClickListener(this::saatMenuDipilih);
        binding.tombolTulis.setOnClickListener(v ->
                startActivity(new Intent(this, TulisActivity.class)));
        binding.tombolCobaLagi.setOnClickListener(v -> viewModel.cobaLagi());

        viewModel.pengguna().observe(this, sekarang -> {
            if (sekarang == null) {
                bukaLayarMasuk();
            }
        });
        viewModel.keadaan().observe(this, this::tampilkan);
        viewModel.tersambung().observe(this, ya ->
                binding.teksPutus.setVisibility(ya ? View.GONE : View.VISIBLE));
        viewModel.info().observe(this, this::tampilkanInfo);
    }

    private void tampilkan(KeadaanKabar keadaan) {
        boolean memuat = keadaan.daftar() == null && !keadaan.gagal();
        boolean kosong = keadaan.daftar() != null && keadaan.daftar().isEmpty();
        binding.tandaMemuat.setVisibility(memuat ? View.VISIBLE : View.INVISIBLE);
        binding.teksPesan.setText(keadaan.gagal() ? R.string.gagal_baca : R.string.kosong);
        binding.teksPesan.setVisibility(keadaan.gagal() || kosong ? View.VISIBLE : View.GONE);
        binding.tombolCobaLagi.setVisibility(keadaan.gagal() ? View.VISIBLE : View.GONE);
        adapter.submitList(keadaan.daftar());
    }

    private void tampilkanInfo(Integer info) {
        if (info != null) {
            Snackbar.make(binding.tombolTulis, info, Snackbar.LENGTH_LONG)
                    .setAnchorView(binding.tombolTulis)
                    .show();
            viewModel.infoSudahTampil();
        }
    }

    private boolean saatMenuDipilih(MenuItem item) {
        if (item.getItemId() == R.id.menuKeluar) {
            viewModel.keluar();
            return true;
        }
        return false;
    }

    private void tanyaHapus(Kabar kabar) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.hapus_judul)
                .setMessage(kabar.judul())
                .setPositiveButton(R.string.hapus, (d, tombol) -> viewModel.hapus(kabar))
                .setNegativeButton(R.string.batal, null)
                .show();
    }

    private void bukaLayarMasuk() {
        startActivity(new Intent(this, MasukActivity.class));
        finish();
    }
}
