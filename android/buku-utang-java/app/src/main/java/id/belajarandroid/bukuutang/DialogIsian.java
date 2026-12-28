package id.belajarandroid.bukuutang;

import android.content.Context;
import android.content.DialogInterface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;

import androidx.annotation.StringRes;
import androidx.appcompat.app.AlertDialog;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.function.Consumer;
import java.util.function.ObjLongConsumer;

import id.belajarandroid.bukuutang.databinding.DialogJumlahBinding;
import id.belajarandroid.bukuutang.databinding.DialogNamaBinding;

final class DialogIsian {

    private DialogIsian() {
    }

    static void nama(Context context, Consumer<String> simpan) {
        DialogNamaBinding isi = DialogNamaBinding.inflate(LayoutInflater.from(context));
        AlertDialog dialog = tampilkan(context, R.string.tambah_orang, isi.getRoot(),
                () -> simpan.accept(isi.isianNama.getText().toString()));
        isi.isianNama.addTextChangedListener(new PengamatTeks(teks ->
                tombolSimpan(dialog, !teks.trim().isEmpty())));
        isi.isianNama.requestFocus();
    }

    /** Menerima keterangan dan jumlahnya. Tombol Simpan mati selama jumlahnya belum benar. */
    static void jumlah(Context context, @StringRes int judul, long maksimal,
            ObjLongConsumer<String> simpan) {
        DialogJumlahBinding isi = DialogJumlahBinding.inflate(LayoutInflater.from(context));
        isi.wadahJumlah.setHelperText(
                context.getString(R.string.paling_banyak, Rupiah.tulis(maksimal)));
        AlertDialog dialog = tampilkan(context, judul, isi.getRoot(), () -> simpan.accept(
                isi.isianKeterangan.getText().toString(),
                Rupiah.baca(isi.isianJumlah.getText().toString())));
        isi.isianJumlah.addTextChangedListener(new PengamatTeks(teks -> {
            long nilai = Rupiah.baca(teks);
            tombolSimpan(dialog, nilai > 0 && nilai <= maksimal);
        }));
        isi.isianJumlah.requestFocus();
    }

    private static AlertDialog tampilkan(Context context, @StringRes int judul, View isi,
            Runnable simpan) {
        AlertDialog dialog = new MaterialAlertDialogBuilder(context)
                .setTitle(judul)
                .setView(isi)
                .setPositiveButton(R.string.simpan, (d, tombol) -> simpan.run())
                .setNegativeButton(R.string.batal, null)
                .create();
        dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE);
        dialog.show();
        tombolSimpan(dialog, false);
        return dialog;
    }

    private static void tombolSimpan(AlertDialog dialog, boolean nyala) {
        dialog.getButton(DialogInterface.BUTTON_POSITIVE).setEnabled(nyala);
    }
}
