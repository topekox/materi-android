package id.belajarandroid.kebun;

import java.util.List;

/** Layar daftar selalu berada di tepat satu dari tiga keadaan ini. */
public sealed interface KeadaanDaftar {

    record Memuat() implements KeadaanDaftar {
    }

    /** Menyegarkan berarti daftar lama masih tampil selama yang baru dimuat. */
    record Berhasil(List<Tanaman> daftar, boolean menyegarkan) implements KeadaanDaftar {
    }

    record Gagal(Pesan pesan) implements KeadaanDaftar {
    }
}
