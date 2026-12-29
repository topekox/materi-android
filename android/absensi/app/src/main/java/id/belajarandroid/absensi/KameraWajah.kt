package id.belajarandroid.absensi

import androidx.annotation.OptIn
import androidx.camera.compose.CameraXViewfinder
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.core.SurfaceRequest
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.lifecycle.awaitInstance
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.Face
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetector
import com.google.mlkit.vision.face.FaceDetectorOptions
import java.util.concurrent.Executors
import kotlinx.coroutines.awaitCancellation

/** Menampilkan kamera depan dan melaporkan wajah di setiap gambar. Gambarnya tidak disimpan. */
@Composable
fun KameraWajah(
    saatWajah: (List<Wajah>) -> Unit,
    saatGagal: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val pemilik = LocalLifecycleOwner.current
    val wajahTerbaru by rememberUpdatedState(saatWajah)
    val gagalTerbaru by rememberUpdatedState(saatGagal)
    var permintaan by remember { mutableStateOf<SurfaceRequest?>(null) }

    LaunchedEffect(pemilik) {
        val pekerja = Executors.newSingleThreadExecutor()
        val pencari = FaceDetection.getClient(PENGATURAN)
        val penyedia = ProcessCameraProvider.awaitInstance(context)

        val tampilan = Preview.Builder().build()
        tampilan.setSurfaceProvider { permintaan = it }
        val analisis = ImageAnalysis.Builder()
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .build()
        analisis.setAnalyzer(pekerja) { gambar -> pencari.cari(gambar) { wajahTerbaru(it) } }

        try {
            penyedia.bindToLifecycle(pemilik, CameraSelector.DEFAULT_FRONT_CAMERA, tampilan, analisis)
            awaitCancellation()
        } catch (_: IllegalArgumentException) {
            gagalTerbaru()
        } finally {
            penyedia.unbind(tampilan, analisis)
            analisis.clearAnalyzer()
            pencari.close()
            pekerja.shutdown()
        }
    }

    permintaan?.let { CameraXViewfinder(surfaceRequest = it, modifier = modifier) }
}

private val PENGATURAN = FaceDetectorOptions.Builder()
    .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
    // Tanpa ini, ML Kit tidak menghitung apakah matanya terbuka.
    .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL)
    .setMinFaceSize(0.15f)
    .enableTracking()
    .build()

@OptIn(ExperimentalGetImage::class)
private fun FaceDetector.cari(gambar: ImageProxy, saatSelesai: (List<Wajah>) -> Unit) {
    val isi = gambar.image ?: return gambar.close()
    val putaran = gambar.imageInfo.rotationDegrees
    // Sensor kamera dipasang miring, jadi lebar dan tingginya bisa tertukar.
    val tegak = putaran == 90 || putaran == 270
    val lebar = if (tegak) gambar.height else gambar.width
    val tinggi = if (tegak) gambar.width else gambar.height

    process(InputImage.fromMediaImage(isi, putaran))
        .addOnSuccessListener { semua -> saatSelesai(semua.map { it.keWajah(lebar, tinggi) }) }
        // Gambar berikutnya baru dikirim setelah yang ini ditutup.
        .addOnCompleteListener { gambar.close() }
}

private fun Face.keWajah(lebar: Int, tinggi: Int): Wajah {
    val kiri = leftEyeOpenProbability
    val kanan = rightEyeOpenProbability
    return Wajah(
        id = trackingId,
        lebar = boundingBox.width().toFloat() / lebar,
        tengahX = boundingBox.exactCenterX() / lebar,
        tengahY = boundingBox.exactCenterY() / tinggi,
        menoleh = headEulerAngleY,
        miring = headEulerAngleZ,
        mataTerbuka = if (kiri != null && kanan != null) (kiri + kanan) / 2 else null
    )
}
