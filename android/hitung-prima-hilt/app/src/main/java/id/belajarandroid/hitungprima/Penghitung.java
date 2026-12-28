package id.belajarandroid.hitungprima;

import java.util.function.IntConsumer;

public interface Penghitung {

    int hitung(int batas, IntConsumer saatMaju) throws InterruptedException;
}
