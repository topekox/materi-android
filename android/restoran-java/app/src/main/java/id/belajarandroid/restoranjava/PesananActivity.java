package id.belajarandroid.restoranjava;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import dagger.hilt.android.AndroidEntryPoint;
import id.belajarandroid.restoranjava.databinding.ActivityPesananBinding;

@AndroidEntryPoint
public class PesananActivity extends AppCompatActivity {

    private static final long JEDA = 3_000;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable pantau = this::pantau;
    private ActivityPesananBinding binding;
    private PesananViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        binding = ActivityPesananBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        JarakTepi.pasang(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(PesananViewModel.class);
        binding.bilahAtas.setNavigationOnClickListener(v -> finish());
        binding.tombolBatal.setOnClickListener(v -> tanyaBatal());

        viewModel.pesanan().observe(this, this::tampilkan);
        viewModel.masalah().observe(this, pesan -> {
            binding.teksMasalah.setVisibility(pesan == null ? View.GONE : View.VISIBLE);
            binding.teksMasalah.setText(pesan == null ? "" : pesan.tulis(this));
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        pantau();
    }

    /** Berhenti bertanya saat layarnya tidak terlihat, supaya hemat baterai dan kuota. */
    @Override
    protected void onStop() {
        super.onStop();
        handler.removeCallbacks(pantau);
    }

    private void pantau() {
        viewModel.segarkan();
        handler.postDelayed(pantau, JEDA);
    }

    private void tampilkan(Pesanan pesanan) {
        if (pesanan == null) {
            Toast.makeText(this, R.string.pesanan_hilang, Toast.LENGTH_LONG).show();
            finish();
            return;
        }
        Status status = pesanan.status();
        binding.bilahAtas.setTitle(getString(
                R.string.nomor_dan_meja, pesanan.nomor(), pesanan.meja()));
        binding.teksStatus.setText(status.teks);
        binding.kemajuan.setVisibility(
                status == Status.DIBATALKAN ? View.INVISIBLE : View.VISIBLE);
        binding.kemajuan.setMax(Status.LUNAS.ordinal() + 1);
        binding.kemajuan.setProgressCompat(status.ordinal() + 1, true);
        binding.teksIsi.setText(tulisIsi(pesanan));
        binding.teksTotal.setText(getString(R.string.total, Rupiah.tulis(pesanan.total())));
        binding.tombolBatal.setVisibility(status == Status.BARU ? View.VISIBLE : View.GONE);
    }

    private String tulisIsi(Pesanan pesanan) {
        StringBuilder isi = new StringBuilder();
        for (Pesanan.Item item : pesanan.item()) {
            isi.append(getString(R.string.isi_pesanan, item.jumlah(), item.nama(),
                    Rupiah.tulis(item.harga() * item.jumlah())));
            if (!item.catatan().isEmpty()) {
                isi.append("\n").append(getString(R.string.isi_catatan, item.catatan()));
            }
            isi.append("\n");
        }
        return isi.toString().trim();
    }

    private void tanyaBatal() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.tanya_batal)
                .setPositiveButton(R.string.ya_batalkan, (d, tombol) -> viewModel.batalkan())
                .setNegativeButton(R.string.tidak, null)
                .show();
    }
}
