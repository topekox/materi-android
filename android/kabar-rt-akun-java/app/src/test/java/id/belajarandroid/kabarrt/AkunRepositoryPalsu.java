package id.belajarandroid.kabarrt;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

/** Pengganti Firebase di unit test. Jawabannya diberikan oleh test lewat {@link #jawab}. */
class AkunRepositoryPalsu implements AkunRepository {

    final MutableLiveData<Pengguna> pengguna = new MutableLiveData<>();
    String permintaan = "";
    private Selesai menunggu;

    @Override
    public LiveData<Pengguna> pengguna() {
        return pengguna;
    }

    @Override
    public void daftar(String nama, String email, String sandi, Selesai selesai) {
        catat("daftar " + nama + " " + email, selesai);
    }

    @Override
    public void masuk(String email, String sandi, Selesai selesai) {
        catat("masuk " + email, selesai);
    }

    @Override
    public void kirimResetSandi(String email, Selesai selesai) {
        catat("reset " + email, selesai);
    }

    @Override
    public void keluar() {
        pengguna.setValue(null);
    }

    void jawab(Exception kesalahan) {
        menunggu.kabari(kesalahan);
    }

    private void catat(String isi, Selesai selesai) {
        permintaan += isi + ";";
        menunggu = selesai;
    }
}
