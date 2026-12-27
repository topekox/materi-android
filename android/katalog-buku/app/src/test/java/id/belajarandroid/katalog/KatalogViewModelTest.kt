package id.belajarandroid.katalog

import org.junit.Assert.assertEquals
import org.junit.Test

class KatalogViewModelTest {
    private val viewModel = KatalogViewModel()

    @Test
    fun idSetiapBukuBerbeda() {
        assertEquals(200, semuaBuku.map { it.id }.toSet().size)
    }

    @Test
    fun hanyaKategoriTerpilihYangTerlihat() {
        viewModel.pilihKategori(Kategori.SAINS)

        val terlihat = viewModel.keadaan.value.terlihat
        assertEquals(40, terlihat.size)
        assertEquals(setOf(Kategori.SAINS), terlihat.map { it.kategori }.toSet())
    }
}
