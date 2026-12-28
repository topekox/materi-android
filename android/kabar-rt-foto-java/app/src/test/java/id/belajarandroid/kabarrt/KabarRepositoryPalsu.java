package id.belajarandroid.kabarrt;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.util.ArrayList;
import java.util.List;

/** Pengganti database di unit test. Jawabannya diberikan oleh test lewat {@link #jawab}. */
class KabarRepositoryPalsu implements KabarRepository {

    final List<String> permintaan = new ArrayList<>();
    int dibaca;
    private int nomor;
    private Selesai menunggu;

    @Override
    public LiveData<KeadaanKabar> kabar() {
        dibaca++;
        return new MutableLiveData<>(KeadaanKabar.GAGAL);
    }

    @Override
    public LiveData<Boolean> tersambung() {
        return new MutableLiveData<>(true);
    }

    @Override
    public String idBaru() {
        return "kabar" + ++nomor;
    }

    @Override
    public void simpan(String id, Pengguna penulis, String judul, String isi, boolean foto,
            Selesai selesai) {
        permintaan.add("simpan " + id + " " + judul + (foto ? " berfoto" : ""));
        menunggu = selesai;
    }

    @Override
    public void hapus(Kabar kabar, Selesai selesai) {
        permintaan.add("hapus " + kabar.id());
        menunggu = selesai;
    }

    void jawab(Exception kesalahan) {
        menunggu.kabari(kesalahan);
    }
}
