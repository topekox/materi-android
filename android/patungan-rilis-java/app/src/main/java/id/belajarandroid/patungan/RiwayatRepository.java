package id.belajarandroid.patungan;

import java.util.List;

public interface RiwayatRepository {

    /** Yang terbaru lebih dulu. */
    List<Riwayat> semua();

    void simpan(Riwayat riwayat);

    void hapusSemua();
}
