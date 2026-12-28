package id.belajarandroid.restoranjava;

import android.text.Editable;
import android.text.TextWatcher;

import java.util.function.Consumer;

/** TextWatcher yang hanya memerlukan satu lambda. */
class PengamatTeks implements TextWatcher {

    private final Consumer<String> saatBerubah;

    PengamatTeks(Consumer<String> saatBerubah) {
        this.saatBerubah = saatBerubah;
    }

    @Override
    public void beforeTextChanged(CharSequence s, int start, int count, int after) {
    }

    @Override
    public void onTextChanged(CharSequence s, int start, int before, int count) {
        saatBerubah.accept(s.toString());
    }

    @Override
    public void afterTextChanged(Editable s) {
    }
}
