package id.belajarandroid.hitungprima;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

public class PenghitungPrimaTest {

    private final Penghitung penghitung = new PenghitungPrima();

    @Test
    public void jumlahnyaBenar() throws InterruptedException {
        assertEquals(0, penghitung.hitung(1, persen -> { }));
        assertEquals(4, penghitung.hitung(10, persen -> { }));
        assertEquals(25, penghitung.hitung(100, persen -> { }));
        assertEquals(78_498, penghitung.hitung(1_000_000, persen -> { }));
    }

    @Test
    public void kemajuannyaBerakhirDiSeratus() throws InterruptedException {
        List<Integer> kemajuan = new ArrayList<>();
        penghitung.hitung(1_000, kemajuan::add);

        assertEquals(100, kemajuan.size());
        assertEquals(100, (int) kemajuan.get(99));
    }

    @Test
    public void berhentiKalauDiminta() {
        assertThrows(InterruptedException.class, () ->
                penghitung.hitung(1_000, persen -> Thread.currentThread().interrupt()));
    }
}
