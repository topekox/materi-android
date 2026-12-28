package id.belajarandroid.resepjava;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class ResepTest {

    @Test
    public void bahanMengikutiPorsi() {
        Resep telurDadar = Resep.cari(2);
        assertEquals(
                "• 6 butir telur\n• 3 batang daun bawang\n• 3 jumput garam",
                telurDadar.daftarBahan(3));
    }

    @Test(expected = IllegalArgumentException.class)
    public void idYangSalahDitolak() {
        Resep.cari(99);
    }
}
