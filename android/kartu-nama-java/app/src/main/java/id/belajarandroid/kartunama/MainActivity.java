package id.belajarandroid.kartunama;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    private static final int BATAS_SENIOR = 5;

    private TextView teksPengalaman;
    private int tahun = 1;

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

        TextView teksSapaan = findViewById(R.id.teksSapaan);
        teksSapaan.setText(getString(R.string.sapaan, getString(R.string.nama)));

        teksPengalaman = findViewById(R.id.teksPengalaman);
        findViewById(R.id.tombolTambah).setOnClickListener(v -> {
            tahun++;
            tampilkanPengalaman();
        });
        tampilkanPengalaman();
    }

    private void tampilkanPengalaman() {
        teksPengalaman.setText(getResources().getQuantityString(R.plurals.pengalaman, tahun, tahun));

        int warna = tahun >= BATAS_SENIOR ? R.color.senior : R.color.junior;
        teksPengalaman.setTextColor(ContextCompat.getColor(this, warna));
    }
}
