package id.belajarandroid.bukuutang;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.lifecycle.LiveData;
import androidx.room.Room;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;
import java.util.stream.Collectors;

@RunWith(AndroidJUnit4.class)
public class UtangDaoTest {

    private static final long HARI_INI = 20_000;

    @Rule
    public final InstantTaskExecutorRule langsung = new InstantTaskExecutorRule();

    private UtangDatabase database;
    private UtangDao dao;

    @Before
    public void buka() {
        database = Room.inMemoryDatabaseBuilder(
                        InstrumentationRegistry.getInstrumentation().getTargetContext(),
                        UtangDatabase.class)
                .allowMainThreadQueries()
                .build();
        dao = database.dao();
    }

    @After
    public void tutup() {
        database.close();
    }

    @Test
    public void namaYangSamaTidakDibuatDuaKali() {
        long budi = dao.cariAtauBuat("Budi");

        assertEquals(budi, dao.cariAtauBuat("budi"));
        assertEquals(List.of("Budi 0"), daftar(""));
    }

    @Test
    public void sisaAdalahUtangDikurangiPembayaran() {
        long budi = dao.cariAtauBuat("Budi");
        dao.cariAtauBuat("Siti");

        assertTrue(catat(budi, 50_000));
        assertTrue(catat(budi, -20_000));

        assertEquals(List.of("Budi 30000", "Siti 0"), daftar(""));
        assertEquals(List.of("Siti 0"), daftar("IT"));
        assertEquals(Long.valueOf(30_000), ambil(dao.total()));
    }

    @Test
    public void pembayaranTidakBisaMelebihiSisa() {
        long budi = dao.cariAtauBuat("Budi");
        catat(budi, 50_000);

        assertFalse(catat(budi, -50_001));

        assertEquals(50_000, dao.sisa(budi));
    }

    @Test
    public void utangYangSudahDibayarTidakBisaDihapus() {
        long budi = dao.cariAtauBuat("Budi");
        catat(budi, 50_000);
        catat(budi, -20_000);
        List<Transaksi> transaksi = ambil(dao.transaksi(budi));

        assertFalse(dao.batalkan(transaksi.get(1)));
        assertTrue(dao.batalkan(transaksi.get(0)));
        assertTrue(dao.batalkan(transaksi.get(1)));

        assertEquals(0, dao.sisa(budi));
    }

    @Test
    public void jatuhTempoHilangSetelahLunas() {
        long budi = dao.cariAtauBuat("Budi");
        catat(budi, 50_000);
        dao.aturJatuhTempo(budi, HARI_INI);

        catat(budi, -50_000);

        assertNull(ambil(dao.orang(budi)).orang().jatuhTempo());
    }

    @Test
    public void hanyaYangSudahWaktunyaDiingatkan() {
        tempo("Kemarin", HARI_INI - 1);
        tempo("Hari ini", HARI_INI);
        tempo("Besok", HARI_INI + 1);
        catat(dao.cariAtauBuat("Tanpa tanggal"), 10_000);

        assertEquals(List.of("Kemarin 10000", "Hari ini 10000"), tulis(dao.jatuhTempo(HARI_INI)));
    }

    @Test
    public void menghapusOrangIkutMenghapusCatatannya() {
        long budi = dao.cariAtauBuat("Budi");
        catat(budi, 50_000);

        dao.hapusOrang(budi);

        assertNull(ambil(dao.orang(budi)));
        assertEquals(Long.valueOf(0), ambil(dao.total()));
    }

    private void tempo(String nama, long hari) {
        long id = dao.cariAtauBuat(nama);
        catat(id, 10_000);
        dao.aturJatuhTempo(id, hari);
    }

    private boolean catat(long orangId, long jumlah) {
        return dao.catat(new Transaksi(0, orangId, jumlah, "", 1_000));
    }

    private List<String> daftar(String kata) {
        return tulis(ambil(dao.cari(kata)));
    }

    private static List<String> tulis(List<OrangSisa> daftar) {
        return daftar.stream().map(b -> b.orang().nama() + " " + b.sisa())
                .collect(Collectors.toList());
    }

    private static <T> T ambil(LiveData<T> data) {
        InstrumentationRegistry.getInstrumentation().runOnMainSync(
                () -> data.observeForever(nilai -> { }));
        return data.getValue();
    }
}
