package id.belajarandroid.bukuutang;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import java.util.List;

import dagger.hilt.android.AndroidEntryPoint;
import id.belajarandroid.bukuutang.databinding.ActivityMainBinding;

@AndroidEntryPoint
public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private DaftarViewModel viewModel;
    private OrangAdapter adapter;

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

        viewModel = new ViewModelProvider(this).get(DaftarViewModel.class);
        adapter = new OrangAdapter(this::bukaRincian);
        binding.daftar.setAdapter(adapter);
        binding.isianCari.addTextChangedListener(new PengamatTeks(viewModel::cari));
        binding.tombolTambah.setOnClickListener(v ->
                DialogIsian.nama(this, viewModel::tambahOrang));
        binding.bilahAtas.setOnMenuItemClickListener(item -> {
            JadwalPengingat.cobaSekarang(this);
            return true;
        });

        viewModel.daftar().observe(this, this::tampilkan);
        viewModel.total().observe(this, total ->
                binding.teksTotal.setText(Rupiah.tulis(total)));
        viewModel.dibuka().observe(this, id -> {
            if (id != null) {
                viewModel.sudahDibuka();
                bukaRincian(id);
            }
        });
    }

    /** Tanggalnya mungkin sudah berganti sejak layar ini terakhir terlihat. */
    @Override
    protected void onStart() {
        super.onStart();
        adapter.aturHariIni(Tanggal.hariIni());
    }

    private void tampilkan(List<OrangSisa> daftar) {
        adapter.submitList(daftar);
        binding.teksKosong.setVisibility(daftar.isEmpty() ? View.VISIBLE : View.GONE);
        binding.teksKosong.setText(
                viewModel.sedangMencari() ? R.string.tidak_ketemu : R.string.kosong);
    }

    private void bukaRincian(long id) {
        startActivity(new Intent(this, RincianActivity.class)
                .putExtra(RincianViewModel.ID_ORANG, id));
    }
}
