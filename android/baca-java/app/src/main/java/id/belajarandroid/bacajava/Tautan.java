package id.belajarandroid.bacajava;

import java.net.URI;
import java.net.URISyntaxException;

public final class Tautan {

    private Tautan() {
    }

    /** Hanya halaman blog lewat https yang boleh dibuka di dalam aplikasi. */
    public static boolean milikBlog(String alamat) {
        try {
            URI uri = new URI(alamat);
            return "https".equals(uri.getScheme())
                    && "topekox.my.id".equals(uri.getHost())
                    && uri.getPath().startsWith("/materi-android/");
        } catch (URISyntaxException e) {
            return false;
        }
    }
}
