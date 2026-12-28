package id.belajarandroid.stokwarung;

import android.content.Context;
import android.view.LayoutInflater;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AlertDialog;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.List;

import id.belajarandroid.stokwarung.databinding.DialogBarangBinding;

/** Formulir untuk menambah (barang null) atau mengubah barang. */
final class DialogBarang {

    interface Hasil {
        void simpan(Barang barang, String kategori);

        void hapus(Barang barang);
    }

    private DialogBarang() {
    }

    static void tampilkan(Context context, BarangLengkap lengkap, List<String> saran, Hasil hasil) {
        DialogBarangBinding isi = DialogBarangBinding.inflate(LayoutInflater.from(context));
        Barang barang = lengkap == null ? null : lengkap.barang();
        isi.isianKategori.setAdapter(new ArrayAdapter<>(
                context, android.R.layout.simple_list_item_1, saran));
        MaterialAlertDialogBuilder pembuat = new MaterialAlertDialogBuilder(context)
                .setTitle(barang == null ? R.string.tambah_barang : R.string.ubah_barang)
                .setView(isi.getRoot())
                .setPositiveButton(R.string.simpan, (d, tombol) ->
                        hasil.simpan(baca(isi, barang), teks(isi.isianKategori)))
                .setNegativeButton(R.string.batal, null);
        if (barang != null) {
            isi.isianNama.setText(barang.nama());
            isi.isianHarga.setText(String.valueOf(barang.harga()));
            isi.isianStok.setText(String.valueOf(barang.stok()));
            if (lengkap.kategori() != null) {
                isi.isianKategori.setText(lengkap.kategori().nama(), false);
            }
            pembuat.setNeutralButton(R.string.hapus, (d, tombol) -> hasil.hapus(barang));
        }
        AlertDialog dialog = pembuat.show();

        Button simpan = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        PengamatTeks pengamat = new PengamatTeks(teks -> simpan.setEnabled(lengkapDiisi(isi)));
        isi.isianNama.addTextChangedListener(pengamat);
        isi.isianHarga.addTextChangedListener(pengamat);
        isi.isianStok.addTextChangedListener(pengamat);
        simpan.setEnabled(lengkapDiisi(isi));
    }

    private static boolean lengkapDiisi(DialogBarangBinding isi) {
        return !teks(isi.isianNama).isEmpty()
                && !teks(isi.isianHarga).isEmpty()
                && !teks(isi.isianStok).isEmpty();
    }

    /** Id 0 berarti barang baru. Angkanya aman, karena kolomnya hanya menerima 9 digit. */
    private static Barang baca(DialogBarangBinding isi, Barang lama) {
        return new Barang(
                lama == null ? 0 : lama.id(),
                teks(isi.isianNama),
                Integer.parseInt(teks(isi.isianHarga)),
                Integer.parseInt(teks(isi.isianStok)),
                lama == null ? null : lama.kategoriId());
    }

    private static String teks(EditText isian) {
        return isian.getText().toString().trim();
    }
}
