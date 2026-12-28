package id.belajarandroid.bukuutang;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class RupiahTest {

    @Test
    public void yangBenarDibaca() {
        assertEquals(25_000, Rupiah.baca("25000"));
        assertEquals(25_000, Rupiah.baca(" 25.000 "));
        assertEquals(Rupiah.MAKSIMAL, Rupiah.baca("1.000.000.000"));
    }

    @Test
    public void yangSalahMenjadiNol() {
        for (String teks : new String[]{"", "0", "1.5", "-500", "seribu", "1.000.000.001",
                "99999999999999999999"}) {
            assertEquals(teks, 0, Rupiah.baca(teks));
        }
    }
}
