package id.belajarandroid.kabarrt;

import java.util.function.IntConsumer;

public interface FotoRepository {

    /** @param saatMaju menerima kemajuan 0 sampai 100 */
    void unggah(String uid, String idKabar, byte[] jpeg, IntConsumer saatMaju, Selesai selesai);

    void hapus(String uid, String idKabar, Selesai selesai);
}
