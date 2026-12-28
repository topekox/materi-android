package id.belajarandroid.kebun;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Transaction;

import java.util.List;

@Dao
public interface TanamanDao {

    @Query("SELECT * FROM tanaman ORDER BY id")
    LiveData<List<Tanaman>> semua();

    /** Semua diganti dalam satu transaksi, jadi layar tidak sempat melihat tabel kosong. */
    @Transaction
    default void ganti(List<Tanaman> baru) {
        hapusSemua();
        tambahSemua(baru);
    }

    @Query("DELETE FROM tanaman")
    void hapusSemua();

    @Insert
    void tambahSemua(List<Tanaman> daftar);
}
