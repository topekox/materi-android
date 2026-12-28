package id.belajarandroid.bacajava;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class TautanTest {

    @Test
    public void halamanBlogDibukaDiAplikasi() {
        assertTrue(Tautan.milikBlog("https://topekox.my.id/materi-android/java/"));
    }

    @Test
    public void alamatLainDibukaDiLuar() {
        assertFalse(Tautan.milikBlog("https://example.com/materi-android/"));
        assertFalse(Tautan.milikBlog("https://topekox.my.id.example.com/materi-android/"));
        assertFalse(Tautan.milikBlog("http://topekox.my.id/materi-android/"));
        assertFalse(Tautan.milikBlog("mailto:halo@example.com"));
        assertFalse(Tautan.milikBlog("bukan alamat"));
    }
}
