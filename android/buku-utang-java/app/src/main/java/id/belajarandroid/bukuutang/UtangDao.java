package id.belajarandroid.bukuutang;

import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Transaction;

import java.util.List;

@Dao
public interface UtangDao {

    /** Yang jatuh temponya paling dekat di atas, dan yang sudah lunas di bawah. */
    @Query("""
            SELECT orang.*, COALESCE(SUM(transaksi.jumlah), 0) AS sisa
            FROM orang LEFT JOIN transaksi ON transaksi.orangId = orang.id
            WHERE instr(lower(orang.nama), lower(:kata)) > 0
            GROUP BY orang.id
            ORDER BY sisa = 0, orang.jatuhTempo IS NULL, orang.jatuhTempo, orang.nama""")
    LiveData<List<OrangSisa>> cari(String kata);

    @Query("SELECT COALESCE(SUM(jumlah), 0) FROM transaksi")
    LiveData<Long> total();

    /** Null setelah orangnya dihapus. */
    @Nullable
    @Query("""
            SELECT orang.*, COALESCE(SUM(transaksi.jumlah), 0) AS sisa
            FROM orang LEFT JOIN transaksi ON transaksi.orangId = orang.id
            WHERE orang.id = :id
            GROUP BY orang.id""")
    LiveData<OrangSisa> orang(long id);

    @Query("SELECT * FROM transaksi WHERE orangId = :orangId ORDER BY waktu DESC, id DESC")
    LiveData<List<Transaksi>> transaksi(long orangId);

    /** Dipanggil pengingat, jadi langsung mengembalikan isinya, bukan LiveData. */
    @Query("""
            SELECT orang.*, SUM(transaksi.jumlah) AS sisa
            FROM orang JOIN transaksi ON transaksi.orangId = orang.id
            WHERE orang.jatuhTempo <= :hariIni
            GROUP BY orang.id
            HAVING sisa > 0
            ORDER BY orang.jatuhTempo, orang.nama""")
    List<OrangSisa> jatuhTempo(long hariIni);

    @Query("SELECT COALESCE(SUM(jumlah), 0) FROM transaksi WHERE orangId = :orangId")
    long sisa(long orangId);

    @Nullable
    @Query("SELECT id FROM orang WHERE nama = :nama")
    Long idOrang(String nama);

    @Insert
    long tambahOrang(Orang orang);

    @Insert
    long tambahTransaksi(Transaksi transaksi);

    @Query("DELETE FROM transaksi WHERE id = :id")
    void hapusTransaksi(long id);

    @Query("UPDATE orang SET jatuhTempo = :hari WHERE id = :id")
    void aturJatuhTempo(long id, @Nullable Long hari);

    /** Transaksinya ikut terhapus, karena onDelete = CASCADE. */
    @Query("DELETE FROM orang WHERE id = :id")
    void hapusOrang(long id);

    @Transaction
    default long cariAtauBuat(String nama) {
        Long id = idOrang(nama);
        return id != null ? id : tambahOrang(new Orang(0, nama, null));
    }

    /** Mengembalikan false tanpa mengubah apa pun kalau pembayarannya melebihi sisa utang. */
    @Transaction
    default boolean catat(Transaksi transaksi) {
        if (sisa(transaksi.orangId()) + transaksi.jumlah() < 0) {
            return false;
        }
        tambahTransaksi(transaksi);
        rapikan(transaksi.orangId());
        return true;
    }

    /** Mengembalikan false kalau utangnya sudah telanjur dibayar, sehingga sisanya menjadi minus. */
    @Transaction
    default boolean batalkan(Transaksi transaksi) {
        if (sisa(transaksi.orangId()) - transaksi.jumlah() < 0) {
            return false;
        }
        hapusTransaksi(transaksi.id());
        rapikan(transaksi.orangId());
        return true;
    }

    /** Yang sudah lunas tidak perlu diingatkan lagi. */
    private void rapikan(long orangId) {
        if (sisa(orangId) == 0) {
            aturJatuhTempo(orangId, null);
        }
    }
}
