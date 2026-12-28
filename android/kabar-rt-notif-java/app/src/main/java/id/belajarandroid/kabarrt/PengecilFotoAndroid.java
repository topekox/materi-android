package id.belajarandroid.kabarrt;

import android.content.ContentResolver;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.ImageDecoder;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.annotation.RequiresApi;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

public class PengecilFotoAndroid implements PengecilFoto {

    private static final int SISI = 1080;

    private final ContentResolver pembaca;
    private final ExecutorService pekerja = Executors.newSingleThreadExecutor();
    private final Handler utama = new Handler(Looper.getMainLooper());

    public PengecilFotoAndroid(ContentResolver pembaca) {
        this.pembaca = pembaca;
    }

    @Override
    public void kecilkan(String foto, Consumer<byte[]> hasil) {
        pekerja.execute(() -> {
            byte[] jpeg = baca(Uri.parse(foto));
            utama.post(() -> hasil.accept(jpeg));
        });
    }

    private byte[] baca(Uri foto) {
        try {
            Bitmap gambar = Build.VERSION.SDK_INT >= Build.VERSION_CODES.P
                    ? bacaModern(foto)
                    : bacaLama(foto);
            if (gambar == null) {
                return null;
            }
            ByteArrayOutputStream wadah = new ByteArrayOutputStream();
            gambar.compress(Bitmap.CompressFormat.JPEG, 80, wadah);
            return wadah.toByteArray();
        } catch (IOException | SecurityException e) {
            Log.w("KabarRT", "Foto tidak bisa dibuka", e);
            return null;
        }
    }

    @RequiresApi(Build.VERSION_CODES.P)
    private Bitmap bacaModern(Uri foto) throws IOException {
        ImageDecoder.Source sumber = ImageDecoder.createSource(pembaca, foto);
        return ImageDecoder.decodeBitmap(sumber, (dekoder, info, s) -> {
            int lebar = info.getSize().getWidth();
            int tinggi = info.getSize().getHeight();
            int terpanjang = Math.max(lebar, tinggi);
            if (terpanjang > SISI) {
                dekoder.setTargetSize(
                        Math.max(1, lebar * SISI / terpanjang),
                        Math.max(1, tinggi * SISI / terpanjang));
            }
            dekoder.setAllocator(ImageDecoder.ALLOCATOR_SOFTWARE);
        });
    }

    /** Android 8.1 ke bawah. Foto yang diputar kamera bisa tampil miring. */
    private Bitmap bacaLama(Uri foto) throws IOException {
        BitmapFactory.Options ukuran = new BitmapFactory.Options();
        ukuran.inJustDecodeBounds = true;
        try (InputStream isi = pembaca.openInputStream(foto)) {
            BitmapFactory.decodeStream(isi, null, ukuran);
        }
        BitmapFactory.Options pilihan = new BitmapFactory.Options();
        pilihan.inSampleSize = Math.max(1, Math.max(ukuran.outWidth, ukuran.outHeight) / SISI);
        try (InputStream isi = pembaca.openInputStream(foto)) {
            return BitmapFactory.decodeStream(isi, null, pilihan);
        }
    }
}
