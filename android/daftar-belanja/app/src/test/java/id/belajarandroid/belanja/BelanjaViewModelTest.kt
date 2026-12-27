package id.belajarandroid.belanja

import org.junit.Assert.assertEquals
import org.junit.Test

class BelanjaViewModelTest {
    private val viewModel = BelanjaViewModel()

    private fun nama() = viewModel.daftar.value.map { it.nama }

    @Test
    fun barangKembaliKePosisiSemula() {
        val awal = nama()
        val telur = viewModel.daftar.value[1]

        val posisi = viewModel.hapus(telur)
        viewModel.kembalikan(telur, posisi)

        assertEquals(awal, nama())
    }

    @Test
    fun namaKosongTidakDitambahkan() {
        viewModel.tambah("   ")

        assertEquals(4, viewModel.daftar.value.size)
    }
}
