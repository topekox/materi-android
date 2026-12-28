package id.belajarandroid.patungan;

/**
 * Semua yang tampil di layar. {@code hasil} null kalau belum bisa dihitung, dan
 * {@code kesalahan} null kalau isiannya benar atau masih kosong.
 */
public record KeadaanPatungan(int orang, HasilPatungan hasil, KesalahanIsian kesalahan) {
}
