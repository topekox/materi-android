package id.belajarandroid.stokwarung;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;

import java.util.List;

@Dao
public interface BarangDao {

    @Transaction
    @Query("""
            SELECT * FROM barang
            WHERE instr(lower(nama), lower(:kata)) > 0
            ORDER BY CASE WHEN :stokDulu THEN stok END, nama COLLATE NOCASE""")
    LiveData<List<BarangLengkap>> cari(String kata, boolean stokDulu);

    @Query("""
            SELECT kategori.id, kategori.nama, COUNT(barang.id) AS jumlah
            FROM kategori LEFT JOIN barang ON barang.kategoriId = kategori.id
            GROUP BY kategori.id
            ORDER BY kategori.nama""")
    LiveData<List<KategoriJumlah>> kategori();

    @Query("SELECT COALESCE(SUM(harga * stok), 0) FROM barang")
    LiveData<Long> nilaiStok();

    @Insert
    long tambah(Barang barang);

    @Update
    void ubah(Barang barang);

    @Delete
    void hapus(Barang barang);

    @Query("UPDATE barang SET stok = MAX(0, stok + :selisih) WHERE id = :id")
    void ubahStok(long id, int selisih);

    @Insert
    long tambahKategori(Kategori kategori);

    /** Null kalau belum ada. */
    @Query("SELECT id FROM kategori WHERE nama = :nama")
    Long idKategori(String nama);

    @Query("DELETE FROM kategori WHERE id = :id")
    void hapusKategori(long id);

    /** Kategori yang belum ada dibuat dulu. Kalau satu langkah gagal, semuanya dibatalkan. */
    @Transaction
    default void simpan(Barang barang, String namaKategori) {
        Barang siap = barang.denganKategori(cariAtauBuat(namaKategori));
        if (siap.id() == 0) {
            tambah(siap);
        } else {
            ubah(siap);
        }
    }

    /** Kategorinya mungkin sudah dihapus sejak barang ini dihapus. */
    @Transaction
    default void kembalikan(Barang barang) {
        boolean masihAda = barang.kategoriId() != null && adaKategori(barang.kategoriId());
        tambah(masihAda ? barang : barang.denganKategori(null));
    }

    @Query("SELECT EXISTS(SELECT 1 FROM kategori WHERE id = :id)")
    boolean adaKategori(long id);

    private Long cariAtauBuat(String nama) {
        if (nama.isEmpty()) {
            return null;
        }
        Long id = idKategori(nama);
        return id != null ? id : Long.valueOf(tambahKategori(new Kategori(0, nama)));
    }
}
