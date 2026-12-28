package id.belajarandroid.patungan;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import org.junit.Test;
import org.junit.experimental.runners.Enclosed;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import org.junit.runners.Parameterized.Parameters;

@RunWith(Enclosed.class)
public class NominalTest {

    @RunWith(Parameterized.class)
    public static class YangDiterima {

        @Parameters(name = "\"{0}\" dibaca {1}")
        public static Object[][] kasus() {
            return new Object[][]{
                    {"25000", 25_000L},
                    {"25.000", 25_000L},
                    {"1.250.000", 1_250_000L},
                    {" 500 ", 500L},
                    {"007", 7L},
                    {"1.000.000.000", 1_000_000_000L},
            };
        }

        private final String teks;
        private final long rupiah;

        public YangDiterima(String teks, long rupiah) {
            this.teks = teks;
            this.rupiah = rupiah;
        }

        @Test
        public void dibaca() throws IsianSalahException {
            assertEquals(rupiah, Nominal.baca(teks));
        }
    }

    @RunWith(Parameterized.class)
    public static class YangDitolak {

        @Parameters(name = "\"{0}\" ditolak: {1}")
        public static Object[][] kasus() {
            return new Object[][]{
                    {"", KesalahanIsian.BUKAN_ANGKA},
                    {"seribu", KesalahanIsian.BUKAN_ANGKA},
                    {"-500", KesalahanIsian.BUKAN_ANGKA},
                    {"1.5", KesalahanIsian.BUKAN_ANGKA},
                    {"0", KesalahanIsian.NOL},
                    {"1.000.000.001", KesalahanIsian.TERLALU_BESAR},
                    {"99999999999999999999", KesalahanIsian.TERLALU_BESAR},
            };
        }

        private final String teks;
        private final KesalahanIsian kesalahan;

        public YangDitolak(String teks, KesalahanIsian kesalahan) {
            this.teks = teks;
            this.kesalahan = kesalahan;
        }

        @Test
        public void ditolak() {
            IsianSalahException e = assertThrows(IsianSalahException.class,
                    () -> Nominal.baca(teks));

            assertEquals(kesalahan, e.kesalahan());
        }
    }

    public static class Menulis {

        @Test
        public void memakaiTitikPemisahRibuan() {
            assertEquals("Rp 1.250.000", Nominal.tulis(1_250_000));
        }
    }
}
