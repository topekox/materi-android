package id.belajarandroid.kabarrt;

import java.util.function.Consumer;

public interface PengecilFoto {

    /** Hasilnya JPEG kecil, atau null kalau foto di alamat itu tidak bisa dibuka. */
    void kecilkan(String foto, Consumer<byte[]> hasil);
}
