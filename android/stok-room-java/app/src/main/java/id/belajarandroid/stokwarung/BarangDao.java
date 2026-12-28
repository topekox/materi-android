package id.belajarandroid.stokwarung;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface BarangDao {

    @Query("""
            SELECT * FROM barang
            WHERE instr(lower(nama), lower(:kata)) > 0
            ORDER BY nama COLLATE NOCASE""")
    LiveData<List<Barang>> cari(String kata);

    @Query("SELECT COALESCE(SUM(harga * stok), 0) FROM barang")
    LiveData<Long> nilaiStok();

    @Insert
    long tambah(Barang barang);

    @Insert
    void tambahSemua(List<Barang> daftar);

    @Update
    void ubah(Barang barang);

    @Delete
    void hapus(Barang barang);

    @Query("UPDATE barang SET stok = MAX(0, stok + :selisih) WHERE id = :id")
    void ubahStok(long id, int selisih);
}
