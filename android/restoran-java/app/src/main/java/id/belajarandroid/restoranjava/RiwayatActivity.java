package id.belajarandroid.restoranjava;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.lifecycle.ViewModelProvider;

import dagger.hilt.android.AndroidEntryPoint;
import id.belajarandroid.restoranjava.databinding.ActivityRiwayatBinding;

@AndroidEntryPoint
public class RiwayatActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        ActivityRiwayatBinding binding = ActivityRiwayatBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        JarakTepi.pasang(binding.getRoot());

        RiwayatAdapter adapter = new RiwayatAdapter(pesanan ->
                startActivity(new Intent(this, PesananActivity.class)
                        .putExtra(PesananViewModel.ID_PESANAN, pesanan.id())));
        binding.daftar.setAdapter(adapter);
        binding.bilahAtas.setNavigationOnClickListener(v -> finish());

        new ViewModelProvider(this).get(RiwayatViewModel.class).pesanan().observe(this, daftar -> {
            adapter.submitList(daftar);
            binding.teksKosong.setVisibility(daftar.isEmpty() ? View.VISIBLE : View.GONE);
        });
    }
}
