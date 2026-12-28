package id.belajarandroid.halojava;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Acara yang berulang setiap tahun. */
public record Acara(String nama, int bulan, int tanggal) {

    public long sisaHari(LocalDate hariIni) {
        LocalDate berikutnya = LocalDate.of(hariIni.getYear(), bulan, tanggal);
        if (berikutnya.isBefore(hariIni)) {
            berikutnya = berikutnya.plusYears(1);
        }
        return ChronoUnit.DAYS.between(hariIni, berikutnya);
    }

    public String keterangan(LocalDate hariIni) {
        int sisa = (int) sisaHari(hariIni);
        return switch (sisa) {
            case 0 -> "Hari ini " + nama + "!";
            case 1 -> "Besok " + nama;
            default -> sisa + " hari lagi menuju " + nama;
        };
    }
}
