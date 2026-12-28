package id.belajarandroid.hitungprima;

import java.util.function.IntConsumer;

/** Sengaja memakai cara yang lambat, supaya ada pekerjaan berat untuk dicoba. */
public final class PenghitungPrima {

    private PenghitungPrima() {
    }

    /**
     * Menghitung banyaknya bilangan prima dari 2 sampai {@code batas}.
     *
     * @param saatMaju dipanggil setiap kali kemajuannya bertambah satu persen
     * @throws InterruptedException kalau thread-nya diminta berhenti
     */
    public static int hitung(int batas, IntConsumer saatMaju) throws InterruptedException {
        int jumlah = 0;
        int persen = 0;
        for (int angka = 2; angka <= batas; angka++) {
            if (prima(angka)) {
                jumlah++;
            }
            int persenBaru = (int) (angka * 100L / batas);
            if (persenBaru > persen) {
                persen = persenBaru;
                saatMaju.accept(persen);
                if (Thread.interrupted()) {
                    throw new InterruptedException();
                }
            }
        }
        return jumlah;
    }

    private static boolean prima(int angka) {
        for (int pembagi = 2; (long) pembagi * pembagi <= angka; pembagi++) {
            if (angka % pembagi == 0) {
                return false;
            }
        }
        return true;
    }
}
