package id.belajarandroid.kabarrt;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;

/** Pengganti Cloud Storage di unit test. */
class FotoRepositoryPalsu implements FotoRepository {

    final List<String> permintaan = new ArrayList<>();
    private Selesai menunggu;

    @Override
    public void unggah(String uid, String idKabar, byte[] jpeg, IntConsumer saatMaju,
            Selesai selesai) {
        permintaan.add("unggah " + uid + "/" + idKabar);
        saatMaju.accept(50);
        menunggu = selesai;
    }

    @Override
    public void hapus(String uid, String idKabar, Selesai selesai) {
        permintaan.add("hapus " + uid + "/" + idKabar);
        menunggu = selesai;
    }

    void jawab(Exception kesalahan) {
        menunggu.kabari(kesalahan);
    }
}
