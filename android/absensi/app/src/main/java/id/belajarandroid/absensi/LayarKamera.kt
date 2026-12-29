package id.belajarandroid.absensi

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import id.belajarandroid.absensi.ui.theme.AbsensiTheme

@Composable
fun LayarKamera(saatKembali: () -> Unit, viewModel: KameraViewModel = hiltViewModel()) {
    var tanpaKamera by remember { mutableStateOf(false) }
    val hasil = viewModel.hasil

    Scaffold(
        topBar = { BilahAtas("Absen ${viewModel.jenis.label.lowercase()}: ${viewModel.nama}", saatKembali) }
    ) { batas ->
        Box(modifier = Modifier.fillMaxSize().padding(batas)) {
            when {
                hasil != null -> Pesan(hasil, "Selesai", saatKembali)
                tanpaKamera -> Pesan("Kamera depan tidak bisa dibuka.", "Kembali", saatKembali)
                else -> DenganIzinKamera {
                    BingkaiWajah(viewModel.petunjuk) {
                        KameraWajah(
                            saatWajah = viewModel::saatWajah,
                            saatGagal = { tanpaKamera = true },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DenganIzinKamera(isi: @Composable () -> Unit) {
    val context = LocalContext.current
    var diizinkan by remember { mutableStateOf(context.bolehMemakaiKamera()) }
    // Android tidak menampilkan dialognya lagi setelah dua kali ditolak.
    var harusLewatPengaturan by rememberSaveable { mutableStateOf(false) }
    val peminta = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        diizinkan = it
        harusLewatPengaturan = !it && !context.bolehBertanyaLagi()
    }

    // Izinnya bisa berubah di Pengaturan selama aplikasi ditinggal.
    LifecycleResumeEffect(Unit) {
        diizinkan = context.bolehMemakaiKamera()
        onPauseOrDispose { }
    }

    if (diizinkan) {
        isi()
    } else if (harusLewatPengaturan) {
        Pesan("Izin kamera ditolak. Aktifkan lewat Pengaturan.", "Buka Pengaturan") {
            val alamat = Uri.fromParts("package", context.packageName, null)
            context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, alamat))
        }
    } else {
        Pesan(
            "Kamera dipakai untuk memastikan ada orang di depan HP. Tidak ada foto yang disimpan.",
            "Izinkan kamera"
        ) { peminta.launch(Manifest.permission.CAMERA) }
    }
}

private fun Context.bolehMemakaiKamera(): Boolean =
    ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED

private fun Context.bolehBertanyaLagi(): Boolean =
    ActivityCompat.shouldShowRequestPermissionRationale(this as Activity, Manifest.permission.CAMERA)

@Composable
private fun Pesan(teks: String, tombol: String, saatKlik: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically),
        modifier = Modifier.fillMaxSize().padding(32.dp)
    ) {
        Text(text = teks, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        Button(onClick = saatKlik) { Text(text = tombol) }
    }
}

/** Kamera dengan bingkai oval, lalu petunjuk di bawahnya. */
@Composable
private fun BingkaiWajah(petunjuk: Petunjuk, kamera: @Composable () -> Unit) {
    val warna = if (petunjuk == Petunjuk.BERKEDIP) Color(0xFF66BB6A) else Color.White

    Column(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.weight(1f).fillMaxWidth().clipToBounds()) {
            kamera()
            Canvas(modifier = Modifier.fillMaxSize()) {
                val tinggi = minOf(size.height * 0.85f, size.width * 0.95f)
                val ukuran = Size(tinggi * 0.75f, tinggi)
                val awal = Offset((size.width - ukuran.width) / 2, (size.height - ukuran.height) / 2)
                val oval = Path().apply { addOval(Rect(awal, ukuran)) }

                clipPath(oval, ClipOp.Difference) { drawRect(Color.Black.copy(alpha = 0.6f)) }
                drawPath(oval, warna, style = Stroke(width = 4.dp.toPx()))
            }
        }
        Text(
            text = petunjuk.teks,
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
                // Pembaca layar menyebut petunjuk baru tanpa perlu disentuh.
                .semantics { liveRegion = LiveRegionMode.Polite }
        )
    }
}

@Preview(widthDp = 360, heightDp = 720)
@Composable
private fun BingkaiWajahPreview() {
    AbsensiTheme(dynamicColor = false) {
        BingkaiWajah(Petunjuk.BERKEDIP) {
            Box(modifier = Modifier.fillMaxSize().background(Color(0xFF90A4AE)))
        }
    }
}
