package id.belajarandroid.kedaijava;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public class JumlahActivity extends AppCompatActivity {

    private static final String EXTRA_PRODUK = "produk";
    private static final String EXTRA_JUMLAH = "jumlah";

    private int jumlah;
    private TextView teksJumlah;
    private View tombolKurang;

    /** Satu-satunya cara membuka layar ini, supaya nama extra tidak perlu diketahui layar lain. */
    public static Intent buatIntent(Context context, String produk, int jumlah) {
        return new Intent(context, JumlahActivity.class)
                .putExtra(EXTRA_PRODUK, produk)
                .putExtra(EXTRA_JUMLAH, jumlah);
    }

    public static int bacaJumlah(Intent hasil) {
        return hasil.getIntExtra(EXTRA_JUMLAH, 0);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_jumlah);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        TextView teksProduk = findViewById(R.id.teksProduk);
        teksProduk.setText(getIntent().getStringExtra(EXTRA_PRODUK));

        jumlah = savedInstanceState != null
                ? savedInstanceState.getInt(EXTRA_JUMLAH)
                : getIntent().getIntExtra(EXTRA_JUMLAH, 0);

        teksJumlah = findViewById(R.id.teksJumlah);
        tombolKurang = findViewById(R.id.tombolKurang);
        tombolKurang.setOnClickListener(v -> ubah(-1));
        findViewById(R.id.tombolTambah).setOnClickListener(v -> ubah(1));
        findViewById(R.id.tombolSimpan).setOnClickListener(v -> {
            setResult(RESULT_OK, new Intent().putExtra(EXTRA_JUMLAH, jumlah));
            finish();
        });
        ubah(0);
    }

    private void ubah(int selisih) {
        jumlah += selisih;
        teksJumlah.setText(getString(R.string.jumlah, jumlah));
        tombolKurang.setEnabled(jumlah > 0);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(EXTRA_JUMLAH, jumlah);
    }
}
