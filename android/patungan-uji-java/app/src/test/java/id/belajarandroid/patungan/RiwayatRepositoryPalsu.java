package id.belajarandroid.patungan;

import java.util.ArrayList;
import java.util.List;

/** Pengganti RiwayatPreferensi: disimpan di memori, tanpa Android. */
class RiwayatRepositoryPalsu implements RiwayatRepository {

    private final List<Riwayat> daftar = new ArrayList<>();

    @Override
    public List<Riwayat> semua() {
        return new ArrayList<>(daftar);
    }

    @Override
    public void simpan(Riwayat riwayat) {
        daftar.add(0, riwayat);
    }

    @Override
    public void hapusSemua() {
        daftar.clear();
    }
}
