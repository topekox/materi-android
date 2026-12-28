package id.belajarandroid.kabarrt;

import androidx.lifecycle.LiveData;

public interface KabarRepository {

    /** Kabar terbaru lebih dulu. Dikirim lagi setiap kali ada perubahan. */
    LiveData<KeadaanKabar> kabar();

    LiveData<Boolean> tersambung();

    /** Nomor baru yang belum dipakai siapa pun. Tidak membutuhkan internet. */
    String idBaru();

    void simpan(String id, Pengguna penulis, String judul, String isi, boolean foto,
            Selesai selesai);

    void hapus(Kabar kabar, Selesai selesai);
}
