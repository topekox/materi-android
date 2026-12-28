package id.belajarandroid.halojava;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.time.LocalDate;

public class MainActivity extends AppCompatActivity {

    private int jumlahSapaan = 0;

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
        Button tombolSapa = findViewById(R.id.tombolSapa);

        tombolSapa.setOnClickListener(v -> {
            jumlahSapaan++;
            teksSapaan.setText(getString(R.string.sapaan, jumlahSapaan));
        });

        Acara kemerdekaan = new Acara("Hari Kemerdekaan", 8, 17);
        TextView teksAcara = findViewById(R.id.teksAcara);
        teksAcara.setText(kemerdekaan.keterangan(LocalDate.now()));

        TextView teksVersi = findViewById(R.id.teksVersi);
        teksVersi.setText(getString(R.string.versi, BuildConfig.VERSION_NAME, BuildConfig.BUILD_TYPE));
    }
}
