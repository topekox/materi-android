package id.belajarandroid.kabarrt;

import androidx.lifecycle.LiveData;

public interface AkunRepository {

    /** Isinya null kalau belum ada yang masuk. */
    LiveData<Pengguna> pengguna();

    void daftar(String nama, String email, String sandi, Selesai selesai);

    void masuk(String email, String sandi, Selesai selesai);

    void kirimResetSandi(String email, Selesai selesai);

    void keluar();
}
