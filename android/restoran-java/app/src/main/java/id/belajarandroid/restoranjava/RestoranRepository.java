package id.belajarandroid.restoranjava;

import androidx.lifecycle.LiveData;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.Executor;
import java.util.function.Consumer;

import javax.inject.Inject;
import javax.inject.Named;
import javax.inject.Singleton;

/** Layar membaca dari Room. Jawaban untuk Consumer datang dari thread lain. */
@Singleton
public class RestoranRepository {

    private final RestoranApi api;
    private final RestoranDao dao;
    private final Executor data;
    private final Executor jaringan;

    @Inject
    public RestoranRepository(RestoranApi api, RestoranDao dao,
            @Named("data") Executor data, @Named("jaringan") Executor jaringan) {
        this.api = api;
        this.dao = dao;
        this.data = data;
        this.jaringan = jaringan;
    }

    public LiveData<List<BarisMenu>> menu(String kategori) {
        return dao.menu(kategori);
    }

    public LiveData<List<String>> kategori() {
        return dao.kategori();
    }

    public LiveData<List<BarisMenu>> keranjang() {
        return dao.keranjang();
    }

    public LiveData<Pengiriman> pengiriman() {
        return dao.amatiPengiriman();
    }

    public LiveData<List<Pesanan>> semuaPesanan() {
        return dao.semuaPesanan();
    }

    public LiveData<Pesanan> pesanan(String id) {
        return dao.pesanan(id);
    }

    public void ubahJumlah(int menuId, int selisih) {
        data.execute(() -> dao.ubahJumlah(menuId, selisih));
    }

    public void ubahCatatan(int menuId, String catatan) {
        data.execute(() -> dao.ubahCatatan(menuId, catatan));
    }

    public void segarkanMenu(Consumer<Hasil<List<Hidangan>>> selesai) {
        jaringan.execute(() -> {
            Hasil<List<Hidangan>> hasil = Hasil.dari(api.menu());
            if (hasil instanceof Hasil.Berhasil<List<Hidangan>> berhasil) {
                dao.gantiMenu(berhasil.data());
            }
            selesai.accept(hasil);
        });
    }

    /** Memberikan null kalau keranjangnya ternyata sudah kosong. */
    public void pesan(int meja, Consumer<Hasil<Pesanan>> selesai) {
        jaringan.execute(() -> {
            PesananBaru baru = dao.mulaiMengirim(UUID.randomUUID().toString(), meja);
            if (baru == null) {
                selesai.accept(null);
                return;
            }
            Hasil<Pesanan> hasil = Hasil.dari(api.pesan(baru));
            if (hasil instanceof Hasil.Berhasil<Pesanan> berhasil) {
                dao.selesaiMemesan(berhasil.data());
            } else if (hasil instanceof Hasil.Ditolak<Pesanan>) {
                dao.bukaKunci();
            }
            // TidakPasti: kuncinya dibiarkan, supaya dikirim ulang dengan id yang sama.
            selesai.accept(hasil);
        });
    }

    public void segarkanPesanan(String id, Consumer<Hasil<Pesanan>> selesai) {
        jaringan.execute(() -> selesai.accept(simpan(id, Hasil.dari(api.pesanan(id)))));
    }

    public void batalkan(String id, Consumer<Hasil<Pesanan>> selesai) {
        jaringan.execute(() -> selesai.accept(simpan(id, Hasil.dari(api.batalkan(id)))));
    }

    private Hasil<Pesanan> simpan(String id, Hasil<Pesanan> hasil) {
        if (hasil instanceof Hasil.Berhasil<Pesanan> berhasil) {
            dao.simpanPesanan(berhasil.data());
        } else if (hasil instanceof Hasil.Ditolak<Pesanan> ditolak && ditolak.kode() == 404) {
            dao.hapusPesanan(id); // Data server hilang setiap kali servernya dimatikan.
        }
        return hasil;
    }
}
