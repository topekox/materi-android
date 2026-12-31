package id.belajarandroid.absensi

import ai.onnxruntime.OnnxTensor
import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.OrtSession
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import dagger.hilt.android.qualifiers.ApplicationContext
import java.nio.FloatBuffer
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.sqrt

private const val SISI = 112

/** Letak mata dan ujung mulut di gambar masukan SFace: mata kiri-kanan, lalu mulut kiri-kanan. */
private val TUJUAN = listOf(
    Titik(38.2946f, 51.6963f), Titik(73.5318f, 51.5014f),
    Titik(41.5493f, 92.3655f), Titik(70.7299f, 92.2041f)
)

/** Mengubah wajah menjadi 128 angka. Wajah orang yang sama menghasilkan angka yang mirip. */
@Singleton
class PengenalWajah @Inject constructor(@param:ApplicationContext private val context: Context) {
    private val lingkungan = OrtEnvironment.getEnvironment()

    /** Memuatnya butuh waktu, jadi baru dilakukan saat pertama dipakai, di thread kamera. */
    private val sesi: OrtSession by lazy {
        context.assets.open("face_recognition_sface_2021dec_int8.onnx")
            .use { lingkungan.createSession(it.readBytes()) }
    }

    /** [titik] berurutan seperti [TUJUAN], menurut letaknya di gambar. */
    fun ciri(gambar: Bitmap, titik: List<Titik>): FloatArray {
        val wajah = luruskan(gambar, titik)
        val piksel = IntArray(SISI * SISI)
        wajah.getPixels(piksel, 0, SISI, 0, 0, SISI, SISI)
        val isi = FloatBuffer.allocate(3 * SISI * SISI)
        for (geser in intArrayOf(16, 8, 0)) for (p in piksel) isi.put((p shr geser and 0xFF).toFloat())
        isi.rewind()

        OnnxTensor.createTensor(lingkungan, isi, longArrayOf(1, 3, SISI.toLong(), SISI.toLong())).use { masukan ->
            sesi.run(mapOf(sesi.inputNames.first() to masukan)).use { hasil ->
                val angka = (hasil.get(0) as OnnxTensor).floatBuffer
                return normal(FloatArray(angka.remaining()).also { angka.get(it) })
            }
        }
    }
}

/** Memutar dan mengubah ukuran, supaya mata dan mulut selalu di tempat yang sama. */
private fun luruskan(gambar: Bitmap, titik: List<Titik>): Bitmap {
    val (a, b, geserX, geserY) = pelurus(titik, TUJUAN)
    val matriks = Matrix()
    matriks.setValues(floatArrayOf(a, -b, geserX, b, a, geserY, 0f, 0f, 1f))
    val hasil = Bitmap.createBitmap(SISI, SISI, Bitmap.Config.ARGB_8888)
    Canvas(hasil).drawBitmap(gambar, matriks, Paint(Paint.FILTER_BITMAP_FLAG))
    return hasil
}
