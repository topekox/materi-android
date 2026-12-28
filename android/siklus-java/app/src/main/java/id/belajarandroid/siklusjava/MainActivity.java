package id.belajarandroid.siklusjava;

import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "Siklus";
    private static final String KUNCI_DISIMPAN = "disimpan";

    private int biasa = 0;
    private int disimpan = 0;
    private TextView teksBiasa;
    private TextView teksDisimpan;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate, savedInstanceState " + (savedInstanceState == null ? "kosong" : "terisi"));
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        if (savedInstanceState != null) {
            disimpan = savedInstanceState.getInt(KUNCI_DISIMPAN);
        }

        teksBiasa = findViewById(R.id.teksBiasa);
        teksDisimpan = findViewById(R.id.teksDisimpan);
        findViewById(R.id.tombolTambah).setOnClickListener(v -> {
            biasa++;
            disimpan++;
            tampilkan();
        });
        findViewById(R.id.tombolTutup).setOnClickListener(v -> finish());
        tampilkan();
    }

    private void tampilkan() {
        teksBiasa.setText(getString(R.string.biasa, biasa));
        teksDisimpan.setText(getString(R.string.disimpan, disimpan));
    }

    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "onStart");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume");
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "onPause");
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "onStop");
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        Log.d(TAG, "onRestart");
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(KUNCI_DISIMPAN, disimpan);
        Log.d(TAG, "onSaveInstanceState");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy, isFinishing = " + isFinishing());
    }
}
