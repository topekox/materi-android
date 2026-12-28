package id.belajarandroid.kedaijava;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    private static final String KUNCI_JUMLAH = "jumlah";

    private int jumlah = 0;
    private TextView teksPesanan;

    private final ActivityResultLauncher<Intent> pemilihJumlah = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            hasil -> {
                if (hasil.getResultCode() == RESULT_OK && hasil.getData() != null) {
                    jumlah = JumlahActivity.bacaJumlah(hasil.getData());
                    tampilkan();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        if (savedInstanceState != null) {
            jumlah = savedInstanceState.getInt(KUNCI_JUMLAH);
        }
        teksPesanan = findViewById(R.id.teksPesanan);
        tampilkan();

        findViewById(R.id.tombolJumlah).setOnClickListener(v ->
                pemilihJumlah.launch(JumlahActivity.buatIntent(this, getString(R.string.produk), jumlah)));
        findViewById(R.id.tombolBagikan).setOnClickListener(v ->
                Aksi.bagikan(this, teksPesanan.getText().toString()));
        findViewById(R.id.tombolTelepon).setOnClickListener(v -> Aksi.telepon(this, "0215550100"));
        findViewById(R.id.tombolEmail).setOnClickListener(v ->
                Aksi.email(this, "kedai@example.com", getString(R.string.judul_email)));
        findViewById(R.id.tombolSitus).setOnClickListener(v -> Aksi.situs(this, "https://example.com"));
    }

    private void tampilkan() {
        teksPesanan.setText(jumlah == 0
                ? getString(R.string.belum_pesan)
                : getString(R.string.pesanan, jumlah, getString(R.string.produk)));
        findViewById(R.id.tombolBagikan).setEnabled(jumlah > 0);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KUNCI_JUMLAH, jumlah);
    }
}
