package id.belajarandroid.cuacajava;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import id.belajarandroid.cuacajava.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    /** Urutannya sama dengan pilihan_tema di strings.xml. */
    private static final int[] MODE = {
            AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM,
            AppCompatDelegate.MODE_NIGHT_NO,
            AppCompatDelegate.MODE_NIGHT_YES
    };

    private ActivityMainBinding binding;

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

        binding.besok.teksHari.setText(String.join("\n", getResources().getStringArray(R.array.ramalan)));
        binding.bilahAtas.setOnMenuItemClickListener(item -> {
            pilihTema();
            return true;
        });
    }

    private void pilihTema() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.tema)
                .setSingleChoiceItems(R.array.pilihan_tema, temaSekarang(), (dialog, posisi) -> {
                    dialog.dismiss();
                    AppCompatDelegate.setDefaultNightMode(MODE[posisi]);
                })
                .show();
    }

    private static int temaSekarang() {
        for (int i = 0; i < MODE.length; i++) {
            if (MODE[i] == AppCompatDelegate.getDefaultNightMode()) {
                return i;
            }
        }
        return 0;
    }
}
