package id.belajarandroid.ceksitus;

import android.os.Bundle;
import android.text.format.DateUtils;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.work.WorkInfo;

import java.util.List;

import id.belajarandroid.ceksitus.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private CatatanCek catatan;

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

        catatan = new CatatanCek(this);
        JadwalCek jadwal = new JadwalCek(this);

        binding.tombolCek.setOnClickListener(v -> jadwal.cekSekarang());
        binding.tombolBatal.setOnClickListener(v -> jadwal.batalkanCekSekarang());
        binding.sakelarBerkala.setOnClickListener(v -> {
            if (binding.sakelarBerkala.isChecked()) {
                jadwal.nyalakanBerkala();
            } else {
                jadwal.matikanBerkala();
            }
        });

        jadwal.keadaanSekali().observe(this, this::tampilkanSekali);
        jadwal.keadaanBerkala().observe(this, this::tampilkanBerkala);
    }

    private void tampilkanSekali(List<WorkInfo> daftar) {
        WorkInfo.State keadaan = daftar.isEmpty() ? null : daftar.get(0).getState();
        boolean berjalan = keadaan != null && !keadaan.isFinished();

        binding.teksKeadaan.setText(teksUntuk(keadaan));
        binding.tombolCek.setEnabled(!berjalan);
        binding.tombolBatal.setEnabled(berjalan);
        tampilkanCatatan();
    }

    private int teksUntuk(WorkInfo.State keadaan) {
        if (keadaan == null) {
            return R.string.belum_dijadwalkan;
        }
        return switch (keadaan) {
            case ENQUEUED, BLOCKED -> R.string.menunggu;
            case RUNNING -> R.string.mengecek;
            case SUCCEEDED -> R.string.selesai;
            case FAILED -> R.string.gagal;
            case CANCELLED -> R.string.dibatalkan;
        };
    }

    private void tampilkanBerkala(List<WorkInfo> daftar) {
        boolean aktif = !daftar.isEmpty() && !daftar.get(0).getState().isFinished();
        binding.sakelarBerkala.setChecked(aktif);
        tampilkanCatatan();
    }

    private void tampilkanCatatan() {
        int kode = catatan.kode();
        if (kode == CatatanCek.BELUM_ADA) {
            binding.teksHasil.setText(R.string.belum_ada_hasil);
            return;
        }
        String waktu = DateUtils.formatDateTime(this, catatan.waktu(),
                DateUtils.FORMAT_SHOW_DATE | DateUtils.FORMAT_SHOW_TIME);
        if (kode == CatatanCek.TIDAK_TERHUBUNG) {
            binding.teksHasil.setText(getString(R.string.hasil_tidak_terhubung, waktu));
        } else if (kode == 200) {
            binding.teksHasil.setText(getString(R.string.hasil_normal, waktu));
        } else {
            binding.teksHasil.setText(getString(R.string.hasil_masalah, kode, waktu));
        }
    }
}
