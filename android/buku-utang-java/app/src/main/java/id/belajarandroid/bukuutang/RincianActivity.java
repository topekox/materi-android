package id.belajarandroid.bukuutang;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

import dagger.hilt.android.AndroidEntryPoint;
import id.belajarandroid.bukuutang.databinding.ActivityRincianBinding;

@AndroidEntryPoint
public class RincianActivity extends AppCompatActivity {

    private static final String PEMILIH = "pemilihTanggal";

    private ActivityRincianBinding binding;
    private RincianViewModel viewModel;

    private final ActivityResultLauncher<String> pemintaIzin = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(), diizinkan -> {
                if (!diizinkan) {
                    Snackbar.make(binding.getRoot(), R.string.izin_ditolak, Snackbar.LENGTH_LONG)
                            .show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        binding = ActivityRincianBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets batas = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout() | WindowInsetsCompat.Type.ime());
            v.setPadding(batas.left, batas.top, batas.right, batas.bottom);
            return insets;
        });

        viewModel = new ViewModelProvider(this).get(RincianViewModel.class);
        TransaksiAdapter adapter = new TransaksiAdapter(this::tanyaBatalkan);
        binding.daftar.setAdapter(adapter);
        binding.bilahAtas.setNavigationOnClickListener(v -> finish());
        binding.bilahAtas.setOnMenuItemClickListener(this::saatMenuDipilih);
        binding.tombolUtang.setOnClickListener(v -> DialogIsian.jumlah(
                this, R.string.tambah_utang, Rupiah.MAKSIMAL,
                (keterangan, jumlah) -> viewModel.utang(jumlah, keterangan)));
        binding.tombolBayar.setOnClickListener(v -> DialogIsian.jumlah(
                this, R.string.catat_bayar, sisa(),
                (keterangan, jumlah) -> viewModel.bayar(jumlah, keterangan)));
        binding.tombolTanggal.setOnClickListener(v -> pilihTanggal());
        dengarkanPemilih(pemilihTerbuka());

        viewModel.orang().observe(this, this::tampilkan);
        viewModel.transaksi().observe(this, daftar -> {
            adapter.submitList(daftar);
            binding.teksKosong.setVisibility(daftar.isEmpty() ? View.VISIBLE : View.GONE);
        });
        viewModel.pesan().observe(this, this::tampilkanPesan);
    }

    private void tampilkan(OrangSisa baris) {
        if (baris == null) {
            finish();
            return;
        }
        Long tempo = baris.orang().jatuhTempo();
        boolean berutang = baris.sisa() > 0;
        binding.bilahAtas.setTitle(baris.orang().nama());
        binding.teksSisa.setText(Rupiah.tulis(baris.sisa()));
        binding.teksKeadaan.setText(
                Keadaan.dari(baris, Tanggal.hariIni()).tulis(this, tempo));
        binding.tombolBayar.setEnabled(berutang);
        binding.tombolTanggal.setVisibility(berutang ? View.VISIBLE : View.GONE);
        binding.tombolTanggal.setText(tempo == null ? R.string.atur_tempo : R.string.ubah_tempo);
        binding.bilahAtas.getMenu().findItem(R.id.menuKirim).setVisible(berutang);
        binding.bilahAtas.getMenu().findItem(R.id.menuHapusTempo).setVisible(tempo != null);
    }

    private long sisa() {
        OrangSisa baris = viewModel.orang().getValue();
        return baris == null ? 0 : baris.sisa();
    }

    private boolean saatMenuDipilih(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.menuKirim) {
            kirimPesan();
        } else if (id == R.id.menuHapusTempo) {
            viewModel.aturJatuhTempo(null);
        } else if (id == R.id.menuHapus) {
            tanyaHapusOrang();
        } else {
            return false;
        }
        return true;
    }

    private void kirimPesan() {
        OrangSisa baris = viewModel.orang().getValue();
        if (baris == null) {
            return;
        }
        Long tempo = baris.orang().jatuhTempo();
        String pesan = tempo == null
                ? getString(R.string.pesan_tagihan, baris.orang().nama(), Rupiah.tulis(baris.sisa()))
                : getString(R.string.pesan_tagihan_tempo, baris.orang().nama(),
                        Rupiah.tulis(baris.sisa()), Tanggal.tulis(tempo));
        startActivity(Intent.createChooser(new Intent(Intent.ACTION_SEND)
                .setType("text/plain")
                .putExtra(Intent.EXTRA_TEXT, pesan), null));
    }

    private void tanyaBatalkan(Transaksi dipilih) {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.tanya_hapus_catatan)
                .setMessage(TransaksiAdapter.tulis(this, dipilih))
                .setPositiveButton(R.string.hapus, (d, tombol) -> viewModel.batalkan(dipilih))
                .setNegativeButton(R.string.batal, null)
                .show();
    }

    private void tanyaHapusOrang() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(getString(R.string.tanya_hapus_orang, binding.bilahAtas.getTitle()))
                .setMessage(R.string.hapus_orang_penjelasan)
                .setPositiveButton(R.string.hapus, (d, tombol) -> viewModel.hapusOrang())
                .setNegativeButton(R.string.batal, null)
                .show();
    }

    private void tampilkanPesan(RincianViewModel.Pesan pesan) {
        if (pesan == null) {
            return;
        }
        viewModel.pesanDitampilkan();
        int teks = switch (pesan) {
            case MELEBIHI_SISA -> R.string.melebihi_sisa;
            case SUDAH_DIBAYAR -> R.string.sudah_dibayar;
            case TERHAPUS -> R.string.terhapus;
        };
        Snackbar snackbar = Snackbar.make(binding.getRoot(), teks, Snackbar.LENGTH_LONG);
        if (pesan == RincianViewModel.Pesan.TERHAPUS) {
            snackbar.setAction(R.string.urungkan, v -> viewModel.urungkan());
        }
        snackbar.show();
    }

    private void pilihTanggal() {
        OrangSisa baris = viewModel.orang().getValue();
        if (baris == null || pemilihTerbuka() != null) {
            return;
        }
        Long tempo = baris.orang().jatuhTempo();
        MaterialDatePicker<Long> pemilih = MaterialDatePicker.Builder.datePicker()
                .setTitleText(R.string.pilih_tempo)
                .setSelection(Tanggal.untukPemilih(tempo == null ? Tanggal.hariIni() : tempo))
                .build();
        dengarkanPemilih(pemilih);
        pemilih.show(getSupportFragmentManager(), PEMILIH);
    }

    /** Setelah HP diputar, pemilihnya dibuka lagi oleh Android, tetapi tanpa pendengarnya. */
    @SuppressWarnings("unchecked")
    private MaterialDatePicker<Long> pemilihTerbuka() {
        return (MaterialDatePicker<Long>) getSupportFragmentManager().findFragmentByTag(PEMILIH);
    }

    private void dengarkanPemilih(MaterialDatePicker<Long> pemilih) {
        if (pemilih == null) {
            return;
        }
        pemilih.addOnPositiveButtonClickListener(waktu -> {
            viewModel.aturJatuhTempo(Tanggal.dariPemilih(waktu));
            mintaIzinNotifikasi();
        });
    }

    private void mintaIzinNotifikasi() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            pemintaIzin.launch(Manifest.permission.POST_NOTIFICATIONS);
        }
    }
}
