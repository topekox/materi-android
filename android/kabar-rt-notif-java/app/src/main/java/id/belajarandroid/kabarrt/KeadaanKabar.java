package id.belajarandroid.kabarrt;

import java.util.List;

/** Daftarnya null selama belum ada jawaban pertama dari server. */
public record KeadaanKabar(List<Kabar> daftar, boolean gagal) {

    static final KeadaanKabar MEMUAT = new KeadaanKabar(null, false);
    static final KeadaanKabar GAGAL = new KeadaanKabar(null, true);
}
