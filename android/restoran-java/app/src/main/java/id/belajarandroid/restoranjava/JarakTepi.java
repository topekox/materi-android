package id.belajarandroid.restoranjava;

import android.view.View;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

final class JarakTepi {

    private JarakTepi() {
    }

    /** Menjauhkan isi layar dari status bar, lubang kamera, tombol navigasi, dan keyboard. */
    static void pasang(View akar) {
        ViewCompat.setOnApplyWindowInsetsListener(akar, (v, insets) -> {
            Insets batas = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout() | WindowInsetsCompat.Type.ime());
            v.setPadding(batas.left, batas.top, batas.right, batas.bottom);
            return insets;
        });
    }
}
