package id.belajarandroid.kontakjava;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    private static final String IZIN = Manifest.permission.READ_CONTACTS;
    private static final String KUNCI_PENGATURAN = "harusLewatPengaturan";

    private TextView teksStatus;
    private Button tombol;
    private boolean harusLewatPengaturan = false;

    private final ActivityResultLauncher<String> pemintaIzin = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(),
            diizinkan -> {
                // Android tidak menampilkan dialognya lagi setelah dua kali ditolak.
                harusLewatPengaturan = !diizinkan && !shouldShowRequestPermissionRationale(IZIN);
                perbarui();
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
            harusLewatPengaturan = savedInstanceState.getBoolean(KUNCI_PENGATURAN);
        }
        teksStatus = findViewById(R.id.teksStatus);
        tombol = findViewById(R.id.tombol);
    }

    /** Izin bisa berubah di Pengaturan, jadi diperiksa setiap kali layar kembali terlihat. */
    @Override
    protected void onResume() {
        super.onResume();
        perbarui();
    }

    private void perbarui() {
        if (ContextCompat.checkSelfPermission(this, IZIN) == PackageManager.PERMISSION_GRANTED) {
            teksStatus.setText(getString(R.string.jumlah_kontak, hitungKontak()));
            tombol.setVisibility(View.GONE);
            return;
        }

        tombol.setVisibility(View.VISIBLE);
        if (harusLewatPengaturan) {
            teksStatus.setText(R.string.ditolak);
            tombol.setText(R.string.buka_pengaturan);
            tombol.setOnClickListener(v -> bukaPengaturan());
        } else {
            teksStatus.setText(shouldShowRequestPermissionRationale(IZIN)
                    ? R.string.penjelasan
                    : R.string.ajakan);
            tombol.setText(R.string.hitung);
            tombol.setOnClickListener(v -> pemintaIzin.launch(IZIN));
        }
    }

    private int hitungKontak() {
        String[] kolom = {ContactsContract.Contacts._ID};
        try (Cursor cursor = getContentResolver().query(
                ContactsContract.Contacts.CONTENT_URI, kolom, null, null, null)) {
            return cursor == null ? 0 : cursor.getCount();
        }
    }

    private void bukaPengaturan() {
        startActivity(new Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.fromParts("package", getPackageName(), null)));
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean(KUNCI_PENGATURAN, harusLewatPengaturan);
    }
}
