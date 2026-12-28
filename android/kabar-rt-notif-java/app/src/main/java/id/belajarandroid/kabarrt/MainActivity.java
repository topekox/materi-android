package id.belajarandroid.kabarrt;

import android.Manifest;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.MenuItem;
import android.view.View;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission;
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
    private LoncengViewModel lonceng;
    private KabarAdapter adapter;
    private final ActivityResultLauncher<String> mintaIzin =
            registerForActivityResult(new RequestPermission(), diizinkan -> {
                lonceng.perbaruiIzin(diizinkan);
                if (diizinkan) {
                    ubahLonceng(true);
                } else {
                    tawarkanPengaturan();
                }
            });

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

        lonceng = new ViewModelProvider(this).get(LoncengViewModel.class);
        lonceng.menyala().observe(this, this::tampilkanLonceng);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (lonceng != null) {
            lonceng.perbaruiIzin(Pemberitahuan.diizinkan(this));
        }
    }

    private void tampilkanLonceng(boolean menyala) {
        MenuItem item = binding.bilahAtas.getMenu().findItem(R.id.menuLonceng);
        item.setIcon(menyala ? R.drawable.ic_lonceng : R.drawable.ic_lonceng_mati);
        item.setTitle(menyala ? R.string.matikan_pengumuman : R.string.nyalakan_pengumuman);
    }

    private void saatLoncengDiketuk() {
        if (Boolean.TRUE.equals(lonceng.menyala().getValue())) {
            ubahLonceng(false);
        } else if (Pemberitahuan.diizinkan(this)) {
            ubahLonceng(true);
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            mintaIzin.launch(Manifest.permission.POST_NOTIFICATIONS);
        } else {
            // Sebelum Android 13 tidak ada dialog izinnya.
            tawarkanPengaturan();
        }
    }

    private void ubahLonceng(boolean nyala) {
        lonceng.ubah(nyala);
        tampilkanInfo(nyala ? R.string.pengumuman_nyala : R.string.pengumuman_mati);
    }

    private void tawarkanPengaturan() {
        Snackbar.make(binding.tombolTulis, R.string.notifikasi_diblokir, Snackbar.LENGTH_LONG)
                .setAnchorView(binding.tombolTulis)
                .setAction(R.string.pengaturan, v -> startActivity(halamanPengaturan()))
                .show();
    }

    private Intent halamanPengaturan() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            return new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                    .putExtra(Settings.EXTRA_APP_PACKAGE, getPackageName());
        }
        // Android 7 belum punya halaman khusus notifikasi, jadi buka info aplikasinya.
        return new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.fromParts("package", getPackageName(), null));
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
        if (item.getItemId() == R.id.menuLonceng) {
            saatLoncengDiketuk();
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
