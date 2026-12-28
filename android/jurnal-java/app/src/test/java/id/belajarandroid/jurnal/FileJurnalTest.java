package id.belajarandroid.jurnal;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.ByteArrayInputStream;
import java.io.IOException;

public class FileJurnalTest {

    @Rule
    public final TemporaryFolder folder = new TemporaryFolder();

    private FileJurnal file;

    @Before
    public void siapkan() {
        file = new FileJurnal(folder.getRoot());
    }

    @Test
    public void yangBelumAdaDianggapKosong() throws IOException {
        assertEquals("", file.baca());
    }

    @Test
    public void isinyaKembaliUtuh() throws IOException {
        String isi = "Baris satu\nBaris dua: café ☕";
        file.simpan(isi);
        assertEquals(isi, new FileJurnal(folder.getRoot()).baca());
    }

    @Test
    public void isiPendekMenggantiIsiPanjang() throws IOException {
        file.simpan("Tulisan yang panjang");
        file.simpan("Pendek");
        assertEquals("Pendek", file.baca());
    }

    @Test
    public void fileTerlaluBesarDitolak() {
        byte[] besar = new byte[FileJurnal.BATAS_BYTE + 1];
        assertThrows(IOException.class, () ->
                FileJurnal.bacaTeks(new ByteArrayInputStream(besar)));
    }
}
