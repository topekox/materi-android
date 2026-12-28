package id.belajarandroid.daftarbacaan;

/** Tidak bisa diubah. Untuk mengganti isinya, buat objek baru. */
public record Buku(long id, String judul, boolean selesai) {

    public Buku denganSelesai(boolean baru) {
        return new Buku(id, judul, baru);
    }
}
