package id.belajarandroid.resepjava;

import java.util.List;

public record Resep(int id, String nama, int menit, List<Bahan> bahan) {

    public static final List<Resep> SEMUA = List.of(
            new Resep(1, "Nasi goreng", 15, List.of(
                    new Bahan("nasi", 200, "gram"),
                    new Bahan("telur", 1, "butir"),
                    new Bahan("kecap manis", 1, "sendok makan"),
                    new Bahan("bawang merah", 3, "siung"))),
            new Resep(2, "Telur dadar", 10, List.of(
                    new Bahan("telur", 2, "butir"),
                    new Bahan("daun bawang", 1, "batang"),
                    new Bahan("garam", 1, "jumput"))),
            new Resep(3, "Sup sayur", 25, List.of(
                    new Bahan("wortel", 1, "buah"),
                    new Bahan("kentang", 1, "buah"),
                    new Bahan("air", 400, "ml"),
                    new Bahan("bawang putih", 2, "siung"))),
            new Resep(4, "Teh tarik", 5, List.of(
                    new Bahan("teh", 1, "kantong"),
                    new Bahan("susu kental manis", 2, "sendok makan"),
                    new Bahan("air panas", 200, "ml"))));

    public static Resep cari(int id) {
        for (Resep resep : SEMUA) {
            if (resep.id == id) {
                return resep;
            }
        }
        throw new IllegalArgumentException("Tidak ada resep dengan id " + id);
    }

    public String daftarBahan(int porsi) {
        StringBuilder teks = new StringBuilder();
        for (Bahan b : bahan) {
            teks.append("• ").append(b.jumlah() * porsi).append(' ')
                    .append(b.satuan()).append(' ').append(b.nama()).append('\n');
        }
        return teks.toString().trim();
    }
}
