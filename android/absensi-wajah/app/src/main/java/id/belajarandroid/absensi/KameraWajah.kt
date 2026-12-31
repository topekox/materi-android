package id.belajarandroid.absensi

import android.graphics.Bitmap
import android.graphics.Matrix
import androidx.camera.compose.CameraXViewfinder
import androidx.camera.core.CameraSelector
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
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.android.gms.tasks.Tasks
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.Face
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetector
import com.google.mlkit.vision.face.FaceDetectorOptions
import com.google.mlkit.vision.face.FaceLandmark
import java.util.concurrent.ExecutionException
import java.util.concurrent.Executors
import kotlinx.coroutines.awaitCancellation

/** Menampilkan kamera depan dan melaporkan wajah di setiap gambar. Gambarnya tidak disimpan. */
@Composable
fun KameraWajah(
    saatGambar: (List<Wajah>, FloatArray?) -> Unit,
    saatGagal: () -> Unit,
    modifier: Modifier = Modifier,
    // Menghasilkan null kalau ciri wajahnya belum dibutuhkan.
    ambilCiri: (Bitmap, Wajah) -> FloatArray? = { _, _ -> null }
) {
    val context = LocalContext.current
    val pemilik = LocalLifecycleOwner.current
    val gambarTerbaru by rememberUpdatedState(saatGambar)
    val ciriTerbaru by rememberUpdatedState(ambilCiri)
    val gagalTerbaru by rememberUpdatedState(saatGagal)
    var permintaan by remember { mutableStateOf<SurfaceRequest?>(null) }

    LaunchedEffect(pemilik) {
        val pekerja = Executors.newSingleThreadExecutor()
        val utama = ContextCompat.getMainExecutor(context)
        val pencari = FaceDetection.getClient(PENGATURAN)
        val penyedia = ProcessCameraProvider.awaitInstance(context)

        val tampilan = Preview.Builder().build()
        tampilan.setSurfaceProvider { permintaan = it }
        val analisis = ImageAnalysis.Builder()
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .build()
        analisis.setAnalyzer(pekerja) { gambar ->
            val tegak = gambar.use { it.tegak() }
            val semua = pencari.cari(tegak)
            val ciri = semua.singleOrNull()?.let { ciriTerbaru(tegak, it) }
            utama.execute { gambarTerbaru(semua, ciri) }
        }

        try {
            penyedia.bindToLifecycle(pemilik, CameraSelector.DEFAULT_FRONT_CAMERA, tampilan, analisis)
            awaitCancellation()
        } catch (_: IllegalArgumentException) {
            gagalTerbaru()
        } finally {
            penyedia.unbind(tampilan, analisis)
            analisis.clearAnalyzer()
            // Ditutup di thread yang sama, setelah gambar terakhir selesai diperiksa.
            pekerja.execute { pencari.close() }
            pekerja.shutdown()
        }
    }

    permintaan?.let { CameraXViewfinder(surfaceRequest = it, modifier = modifier) }
}

private val PENGATURAN = FaceDetectorOptions.Builder()
    .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
    .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL)
    // Letak mata dan mulut dibutuhkan untuk meluruskan wajah.
    .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_ALL)
    .setMinFaceSize(0.15f)
    .enableTracking()
    .build()

/** Sensor kamera dipasang miring, jadi gambarnya diputar dulu. */
private fun ImageProxy.tegak(): Bitmap {
    val mentah = toBitmap()
    val putar = Matrix().apply { postRotate(imageInfo.rotationDegrees.toFloat()) }
    return Bitmap.createBitmap(mentah, 0, 0, mentah.width, mentah.height, putar, true)
}

/** Menunggu ML Kit, jadi hanya boleh dipanggil dari thread kamera. */
private fun FaceDetector.cari(gambar: Bitmap): List<Wajah> = try {
    Tasks.await(process(InputImage.fromBitmap(gambar, 0))).map { it.keWajah(gambar.width, gambar.height) }
} catch (_: ExecutionException) {
    emptyList()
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
        mataTerbuka = if (kiri != null && kanan != null) (kiri + kanan) / 2 else null,
        titik = titik()
    )
}

/** Kedua mata lalu kedua ujung mulut, masing-masing dari kiri ke kanan gambar. */
private fun Face.titik(): List<Titik>? {
    fun pasangan(satu: Int, dua: Int) = listOfNotNull(getLandmark(satu), getLandmark(dua))
        .map { Titik(it.position.x, it.position.y) }
        .sortedBy { it.x }

    val semua = pasangan(FaceLandmark.LEFT_EYE, FaceLandmark.RIGHT_EYE) +
        pasangan(FaceLandmark.MOUTH_LEFT, FaceLandmark.MOUTH_RIGHT)
    return semua.takeIf { it.size == 4 }
}
