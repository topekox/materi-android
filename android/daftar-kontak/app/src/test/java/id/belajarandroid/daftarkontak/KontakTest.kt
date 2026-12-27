package id.belajarandroid.daftarkontak

import org.junit.Assert.assertEquals
import org.junit.Test

class KontakTest {
    private val ani = Kontak(1, "Ani Lestari", "0812-0000-0001", "ani@example.com")
    private val budi = Kontak(2, "Budi", "0812-0000-0002")

    @Test
    fun inisialDariKataPertamaDanTerakhir() {
        assertEquals("AL", ani.inisial)
        assertEquals("B", budi.inisial)
        assertEquals("SP", budi.copy(nama = " siti  nur putri ").inisial)
    }

    @Test
    fun kontakYangBenarTidakPunyaGalat() {
        assertEquals(emptySet<Galat>(), periksa(ani))
        assertEquals(emptySet<Galat>(), periksa(budi))
        assertEquals(emptySet<Galat>(), periksa(budi.copy(telepon = "+62 (812) 0000-0002")))
    }

    @Test
    fun isianYangSalahDitandai() {
        assertEquals(Galat.entries.toSet(), periksa(Kontak(nama = " ", telepon = "12", email = "ani@")))
        assertEquals(setOf(Galat.TELEPON), periksa(budi.copy(telepon = "nomor 081200")))
    }

    @Test
    fun pencarianMengenaliNamaDanNomor() {
        val semua = listOf(ani, budi)

        assertEquals(semua, cari(semua, " "))
        assertEquals(listOf(ani), cari(semua, "lestari"))
        assertEquals(listOf(budi), cari(semua, "08120000 0002"))
        assertEquals(emptyList<Kontak>(), cari(semua, "Citra"))
    }
}
