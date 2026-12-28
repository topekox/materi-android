package id.belajarandroid.resepjava;

import android.app.Dialog;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class PorsiDialog extends DialogFragment {

    public static final String HASIL = "hasilPorsi";
    private static final String PORSI = "porsi";

    public static Bundle buatArgumen(int porsi) {
        Bundle argumen = new Bundle();
        argumen.putInt(PORSI, porsi);
        return argumen;
    }

    public static int bacaPorsi(Bundle hasil) {
        return hasil.getInt(PORSI);
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        String[] pilihan = getResources().getStringArray(R.array.pilihan_porsi);
        int sekarang = requireArguments().getInt(PORSI) - 1;

        return new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.ubah_porsi)
                .setSingleChoiceItems(pilihan, sekarang, (dialog, posisi) -> {
                    getParentFragmentManager().setFragmentResult(HASIL, buatArgumen(posisi + 1));
                    dismiss();
                })
                .setNegativeButton(R.string.batal, null)
                .create();
    }
}
