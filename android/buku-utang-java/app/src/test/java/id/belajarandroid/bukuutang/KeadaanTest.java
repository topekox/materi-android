package id.belajarandroid.bukuutang;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class KeadaanTest {

    private static final long HARI_INI = 20_000;

    @Test
    public void ditentukanOlehSisaDanTanggal() {
        assertEquals(Keadaan.TANPA_TANGGAL, keadaan(50_000, null));
        assertEquals(Keadaan.BELUM, keadaan(50_000, HARI_INI + 1));
        assertEquals(Keadaan.HARI_INI, keadaan(50_000, HARI_INI));
        assertEquals(Keadaan.TERLAMBAT, keadaan(50_000, HARI_INI - 1));
    }

    @Test
    public void yangLunasTidakPernahTerlambat() {
        assertEquals(Keadaan.LUNAS, keadaan(0, HARI_INI - 1));
    }

    private static Keadaan keadaan(long sisa, Long tempo) {
        return Keadaan.dari(new OrangSisa(new Orang(1, "Budi", tempo), sisa), HARI_INI);
    }
}
