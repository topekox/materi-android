package id.belajarandroid.restoranjava;

import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Upsert;

import java.util.ArrayList;
import java.util.List;

@Dao
public interface RestoranDao {

    int JUMLAH_MAKSIMAL = 20;

    /** Kategori kosong berarti semua menu. */
    @Query("""
            SELECT menu.*, COALESCE(keranjang.jumlah, 0) AS jumlah,
                   COALESCE(keranjang.catatan, '') AS catatan
            FROM menu LEFT JOIN keranjang ON keranjang.menuId = menu.id
            WHERE :kategori = '' OR menu.kategori = :kategori
            ORDER BY menu.id""")
    LiveData<List<BarisMenu>> menu(String kategori);

    @Query("SELECT kategori FROM menu GROUP BY kategori ORDER BY MIN(id)")
    LiveData<List<String>> kategori();

    @Query("""
            SELECT menu.*, keranjang.jumlah, keranjang.catatan
            FROM keranjang JOIN menu ON menu.id = keranjang.menuId
            ORDER BY menu.id""")
    LiveData<List<BarisMenu>> keranjang();

    @Nullable
    @Query("SELECT * FROM pengiriman")
    LiveData<Pengiriman> amatiPengiriman();

    @Query("SELECT * FROM pesanan ORDER BY dibuat DESC")
    LiveData<List<Pesanan>> semuaPesanan();

    /** Null kalau pesanannya sudah tidak ada. */
    @Nullable
    @Query("SELECT * FROM pesanan WHERE id = :id")
    LiveData<Pesanan> pesanan(String id);

    @Upsert
    void simpanMenu(List<Hidangan> menu);

    @Query("DELETE FROM menu WHERE id NOT IN (:id)")
    void hapusMenuSelain(List<Integer> id);

    @Query("DELETE FROM keranjang WHERE menuId NOT IN (SELECT id FROM menu)")
    void hapusItemTanpaMenu();

    @Query("SELECT * FROM keranjang ORDER BY menuId")
    List<ItemKeranjang> isiKeranjang();

    @Nullable
    @Query("SELECT * FROM keranjang WHERE menuId = :menuId")
    ItemKeranjang item(int menuId);

    @Upsert
    void simpanItem(ItemKeranjang item);

    @Query("DELETE FROM keranjang WHERE menuId = :menuId")
    void hapusItem(int menuId);

    @Query("DELETE FROM keranjang")
    void kosongkanKeranjang();

    @Nullable
    @Query("SELECT * FROM pengiriman")
    Pengiriman pengiriman();

    @Upsert
    void simpanPengiriman(Pengiriman pengiriman);

    @Query("DELETE FROM pengiriman")
    void bukaKunci();

    @Upsert
    void simpanPesanan(Pesanan pesanan);

    @Query("DELETE FROM pesanan WHERE id = :id")
    void hapusPesanan(String id);

    @Transaction
    default void gantiMenu(List<Hidangan> baru) {
        simpanMenu(baru);
        if (pengiriman() != null) {
            return; // Isi keranjang yang sedang dikirim tidak boleh ikut hilang.
        }
        List<Integer> id = new ArrayList<>();
        for (Hidangan hidangan : baru) {
            id.add(hidangan.id());
        }
        hapusMenuSelain(id);
        hapusItemTanpaMenu();
    }

    @Transaction
    default void ubahJumlah(int menuId, int selisih) {
        if (pengiriman() != null) {
            return;
        }
        ItemKeranjang lama = item(menuId);
        int jumlah = Math.min((lama == null ? 0 : lama.jumlah()) + selisih, JUMLAH_MAKSIMAL);
        if (jumlah <= 0) {
            hapusItem(menuId);
        } else {
            simpanItem(new ItemKeranjang(menuId, jumlah, lama == null ? "" : lama.catatan()));
        }
    }

    @Transaction
    default void ubahCatatan(int menuId, String catatan) {
        ItemKeranjang lama = item(menuId);
        if (lama != null && pengiriman() == null) {
            simpanItem(new ItemKeranjang(menuId, lama.jumlah(), catatan));
        }
    }

    /**
     * Mengunci keranjang, lalu mengembalikan isi yang harus dikirim. Kalau sudah terkunci, id dan
     * mejanya memakai yang lama. Null berarti keranjangnya kosong.
     */
    @Nullable
    @Transaction
    default PesananBaru mulaiMengirim(String idBaru, int meja) {
        List<PesananBaru.Item> item = new ArrayList<>();
        for (ItemKeranjang baris : isiKeranjang()) {
            item.add(new PesananBaru.Item(baris.menuId(), baris.jumlah(), baris.catatan()));
        }
        if (item.isEmpty()) {
            return null;
        }
        Pengiriman kunci = pengiriman();
        if (kunci == null) {
            kunci = new Pengiriman(1, idBaru, meja);
            simpanPengiriman(kunci);
        }
        return new PesananBaru(kunci.idPermintaan(), kunci.meja(), item);
    }

    /** Ketiganya berhasil bersama, atau tidak sama sekali. */
    @Transaction
    default void selesaiMemesan(Pesanan pesanan) {
        simpanPesanan(pesanan);
        kosongkanKeranjang();
        bukaKunci();
    }
}
