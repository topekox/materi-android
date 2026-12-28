package id.belajarandroid.hitungprima;

/** Semua yang perlu diketahui layar, dalam satu objek yang tidak bisa diubah. */
public record KeadaanHitung(Status status, int persen, int jumlah, long milidetik) {

    public enum Status { SIAP, BERJALAN, SELESAI, DIBATALKAN }

    public static KeadaanHitung siap() {
        return new KeadaanHitung(Status.SIAP, 0, 0, 0);
    }

    public static KeadaanHitung berjalan(int persen) {
        return new KeadaanHitung(Status.BERJALAN, persen, 0, 0);
    }

    public static KeadaanHitung selesai(int jumlah, long milidetik) {
        return new KeadaanHitung(Status.SELESAI, 100, jumlah, milidetik);
    }

    public static KeadaanHitung dibatalkan() {
        return new KeadaanHitung(Status.DIBATALKAN, 0, 0, 0);
    }
}
