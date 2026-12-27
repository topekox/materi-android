package id.belajarandroid.album

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.media.ExifInterface
import androidx.core.net.toUri
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import coil3.SingletonImageLoader
import java.io.File
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** Memakai gambar sungguhan, karena BerkasFotoPalsu tidak menyentuh file. */
@RunWith(AndroidJUnit4::class)
class BerkasFotoTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val berkas = BerkasFotoLokal(context, SingletonImageLoader.get(context))
    private val sumber = File(context.cacheDir, "sumber.jpg")

    @After
    fun bersihkan() {
        sumber.delete()
        context.berkasFoto("uji").delete()
    }

    @Test
    fun fotoBesarDikecilkanDanDiluruskan() = runTest {
        // Kamera menyimpan foto tegak sebagai gambar mendatar dengan catatan "putar 90 derajat".
        buatFoto(lebar = 4000, tinggi = 2000)
        ExifInterface(sumber.path).apply {
            setAttribute(ExifInterface.TAG_ORIENTATION, "${ExifInterface.ORIENTATION_ROTATE_90}")
            setAttribute(ExifInterface.TAG_GPS_LATITUDE, "6/1,12/1,0/1")
            setAttribute(ExifInterface.TAG_GPS_LATITUDE_REF, "S")
            saveAttributes()
        }

        assertTrue(berkas.simpan("uji", sumber.toUri().toString()))
        val hasil = BitmapFactory.decodeFile(context.berkasFoto("uji").path)
        assertEquals(1024 to 2048, hasil.width to hasil.height)
        // Bagian kiri yang merah berpindah ke atas.
        assertTrue(Color.red(hasil.getPixel(512, 100)) > 200)
        assertTrue(Color.blue(hasil.getPixel(512, 1900)) > 200)

        val exif = ExifInterface(context.berkasFoto("uji").path)
        assertNull("lokasi tidak ikut tersimpan", exif.getAttribute(ExifInterface.TAG_GPS_LATITUDE))
    }

    @Test
    fun fotoKecilTidakDiperbesar() = runTest {
        buatFoto(lebar = 300, tinggi = 200)
        berkas.simpan("uji", sumber.toUri().toString())
        val hasil = BitmapFactory.decodeFile(context.berkasFoto("uji").path)
        assertEquals(300 to 200, hasil.width to hasil.height)
    }

    @Test
    fun fileYangBukanGambarDitolak() = runTest {
        sumber.writeText("bukan gambar")
        assertFalse(berkas.simpan("uji", sumber.toUri().toString()))
        assertFalse(context.berkasFoto("uji").exists())
    }

    /** Separuh kiri merah, separuh kanan biru. */
    private fun buatFoto(lebar: Int, tinggi: Int) {
        val bitmap = Bitmap.createBitmap(lebar, tinggi, Bitmap.Config.ARGB_8888)
        Canvas(bitmap).apply {
            drawColor(Color.BLUE)
            drawRect(0f, 0f, lebar / 2f, tinggi.toFloat(), Paint().apply { color = Color.RED })
        }
        sumber.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 95, it) }
    }
}
