package id.belajarandroid.bukuutang;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.util.TimeZone;

public class TanggalTest {

    private static final TimeZone JAKARTA = TimeZone.getTimeZone("Asia/Jakarta");
    private static final long JAM = 60 * 60 * 1000L;

    /** 1 Januari 1970 pukul 07.00 di Jakarta, atau 00.00 UTC. */
    private static final long AWAL = 0;

    @Test
    public void hariBergantiTengahMalamWaktuSetempat() {
        assertEquals(0, Tanggal.hari(AWAL, JAKARTA));
        assertEquals("pukul 23.59", 0, Tanggal.hari(AWAL + 17 * JAM - 1, JAKARTA));
        assertEquals("pukul 00.00", 1, Tanggal.hari(AWAL + 17 * JAM, JAKARTA));
    }

    @Test
    public void tanggalDariPemilihTidakBergeser() {
        long tengahMalamUtc = 1_798_588_800_000L;

        long hari = Tanggal.dariPemilih(tengahMalamUtc);

        assertEquals("30 Des 2026", Tanggal.tulis(hari));
        assertEquals(tengahMalamUtc, Tanggal.untukPemilih(hari));
    }

    @Test
    public void pengingatMenungguSampaiPukulSembilan() {
        assertEquals("pukul 07.00", 2 * JAM, JadwalPengingat.jedaSampai(9, AWAL, JAKARTA));
        assertEquals("pukul 09.00", 24 * JAM,
                JadwalPengingat.jedaSampai(9, AWAL + 2 * JAM, JAKARTA));
        assertEquals("pukul 10.00", 23 * JAM,
                JadwalPengingat.jedaSampai(9, AWAL + 3 * JAM, JAKARTA));
    }
}
