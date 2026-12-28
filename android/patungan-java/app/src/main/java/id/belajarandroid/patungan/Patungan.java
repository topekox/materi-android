package id.belajarandroid.patungan;

/** Aturan membagi tagihan. Java murni, jadi bisa diuji tanpa emulator. */
public final class Patungan {

    private Patungan() {
    }

    /**
     * @param persenLayanan biaya layanan, misalnya 10 untuk 10%
     * @param kelipatan     iuran dibulatkan ke atas ke kelipatan ini; 1 berarti tidak dibulatkan
     */
    public static HasilPatungan hitung(long tagihan, int persenLayanan, int orang, int kelipatan) {
        if (orang < 1) {
            throw new IllegalArgumentException("Jumlah orang minimal 1, bukan " + orang);
        }
        long layanan = (tagihan * persenLayanan + 50) / 100;
        long total = tagihan + layanan;
        long perOrang = bagiKeAtas(bagiKeAtas(total, orang), kelipatan) * kelipatan;
        return new HasilPatungan(total, orang, perOrang, perOrang * orang - total);
    }

    /** Pembagian bulat Java membuang sisanya. Di sini sisanya dibulatkan ke atas. */
    private static long bagiKeAtas(long nilai, long pembagi) {
        return (nilai + pembagi - 1) / pembagi;
    }
}
