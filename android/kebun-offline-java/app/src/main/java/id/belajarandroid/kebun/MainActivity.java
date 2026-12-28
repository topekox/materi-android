package id.belajarandroid.kebun;

import android.content.Intent;
import android.os.Bundle;
import android.text.format.DateUtils;
import android.view.MenuItem;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import java.util.List;

import dagger.hilt.android.AndroidEntryPoint;
import id.belajarandroid.kebun.databinding.ActivityMainBinding;

@AndroidEntryPoint
public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private KebunViewModel viewModel;
    private TanamanAdapter adapter;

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

        viewModel = new ViewModelProvider(this).get(KebunViewModel.class);
        adapter = new TanamanAdapter(this::bukaFormulir);
        binding.daftarTanaman.setAdapter(adapter);
        binding.bilahAtas.setOnMenuItemClickListener(this::saatMenuDipilih);
        binding.tarikSegarkan.setOnRefreshListener(viewModel::segarkan);
        binding.tombolCobaLagi.setOnClickListener(v -> viewModel.segarkan());

        viewModel.daftar().observe(this, daftar -> tampilkan());
        viewModel.memuat().observe(this, memuat -> tampilkan());
        viewModel.galat().observe(this, galat -> tampilkan());
    }

    /** Dimuat setiap kali layar tampil, jadi perubahan dari formulir langsung terlihat. */
    @Override
    protected void onStart() {
        super.onStart();
        viewModel.segarkan();
    }

    private boolean saatMenuDipilih(MenuItem item) {
        if (item.getItemId() == R.id.menuMuat) {
            viewModel.segarkan();
        } else if (item.getItemId() == R.id.menuTambah) {
            startActivity(new Intent(this, FormulirActivity.class));
        } else {
            return false;
        }
        return true;
    }

    private void bukaFormulir(Tanaman tanaman) {
        startActivity(FormulirActivity.untuk(this, tanaman));
    }

    /** Layar penuh untuk pesan hanya dipakai kalau tidak ada data yang bisa ditampilkan. */
    private void tampilkan() {
        List<Tanaman> daftar = viewModel.daftar().getValue();
        Pesan galat = viewModel.galat().getValue();
        boolean memuat = Boolean.TRUE.equals(viewModel.memuat().getValue());
        if (daftar == null) {
            return;
        }
        long terakhir = viewModel.terakhirDiperbarui();
        boolean pernahDimuat = terakhir > 0;
        adapter.submitList(daftar);
        binding.tarikSegarkan.setRefreshing(memuat);

        String pesan = null;
        if (!pernahDimuat && galat != null) {
            pesan = galat.tulis(this);
        } else if (pernahDimuat && daftar.isEmpty()) {
            pesan = getString(R.string.kosong);
        }
        binding.teksPesan.setText(pesan);
        binding.panelPesan.setVisibility(pesan != null ? View.VISIBLE : View.GONE);
        binding.tombolCobaLagi.setVisibility(galat != null ? View.VISIBLE : View.GONE);

        binding.teksStatus.setVisibility(pernahDimuat ? View.VISIBLE : View.GONE);
        binding.teksStatus.setText(galat == null
                ? getString(R.string.diperbarui, waktu(terakhir))
                : getString(R.string.data_lama, galat.tulis(this), waktu(terakhir)));
    }

    private String waktu(long milidetik) {
        return DateUtils.formatDateTime(this, milidetik,
                DateUtils.FORMAT_SHOW_DATE | DateUtils.FORMAT_SHOW_TIME | DateUtils.FORMAT_ABBREV_ALL);
    }
}
