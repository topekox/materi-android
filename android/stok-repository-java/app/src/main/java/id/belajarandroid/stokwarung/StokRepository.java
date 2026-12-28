package id.belajarandroid.stokwarung;

import androidx.lifecycle.LiveData;

import java.util.List;

/** Semua yang bisa dilakukan pada data stok. Boleh dipanggil dari main thread. */
public interface StokRepository {

    LiveData<List<BarangLengkap>> cari(String kata, Urutan urutan);

    LiveData<List<KategoriJumlah>> kategori();

    LiveData<Long> nilaiStok();

    LiveData<Urutan> urutan();

    void gantiUrutan(Urutan urutan);

    void simpan(Barang barang, String kategori);

    void ubahStok(Barang barang, int selisih);

    void hapus(Barang barang);

    void kembalikan(Barang barang);

    void hapusKategori(long id);
}
