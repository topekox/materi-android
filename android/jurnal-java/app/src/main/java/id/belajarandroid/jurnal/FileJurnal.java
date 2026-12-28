package id.belajarandroid.jurnal;

import androidx.core.util.AtomicFile;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/** Membaca dan menulis jurnal. Panggil dari thread latar belakang. */
public class FileJurnal {

    /** Batas ukuran file yang boleh dibuka, supaya memori tidak habis. */
    static final int BATAS_BYTE = 200_000;

    private final AtomicFile file;

    public FileJurnal(File folder) {
        file = new AtomicFile(new File(folder, "jurnal.txt"));
    }

    /** Jurnal yang belum pernah disimpan dianggap kosong. */
    public String baca() throws IOException {
        try (InputStream masuk = file.openRead()) {
            return bacaTeks(masuk);
        } catch (FileNotFoundException e) {
            return "";
        }
    }

    /** Kalau gagal di tengah jalan, isi yang lama tetap utuh. */
    public void simpan(String isi) throws IOException {
        FileOutputStream keluar = file.startWrite();
        try {
            keluar.write(isi.getBytes(StandardCharsets.UTF_8));
            file.finishWrite(keluar);
        } catch (IOException e) {
            file.failWrite(keluar);
            throw e;
        }
    }

    static String bacaTeks(InputStream masuk) throws IOException {
        ByteArrayOutputStream hasil = new ByteArrayOutputStream();
        byte[] potongan = new byte[8192];
        int panjang;
        while ((panjang = masuk.read(potongan)) != -1) {
            hasil.write(potongan, 0, panjang);
            if (hasil.size() > BATAS_BYTE) {
                throw new IOException("File terlalu besar");
            }
        }
        return new String(hasil.toByteArray(), StandardCharsets.UTF_8);
    }
}
