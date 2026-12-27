package id.belajarandroid.belanja

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class Barang(
    val id: Int,
    val nama: String,
    val sudahDibeli: Boolean = false
)

val contohBarang = listOf(
    Barang(id = 1, nama = "Beras 5 kg"),
    Barang(id = 2, nama = "Telur 1 kg", sudahDibeli = true),
    Barang(id = 3, nama = "Kopi bubuk"),
    Barang(id = 4, nama = "Sabun cuci")
)

class BelanjaViewModel : ViewModel() {
    private val _daftar = MutableStateFlow(contohBarang)
    val daftar: StateFlow<List<Barang>> = _daftar.asStateFlow()

    private var idBerikutnya = contohBarang.size + 1

    fun tambah(nama: String) {
        val rapi = nama.trim()
        if (rapi.isEmpty()) return

        val barang = Barang(id = idBerikutnya++, nama = rapi)
        _daftar.update { it + barang }
    }

    fun ubahStatus(barang: Barang) {
        _daftar.update { daftar ->
            daftar.map { if (it.id == barang.id) it.copy(sudahDibeli = !it.sudahDibeli) else it }
        }
    }

    fun tandaiSemua() {
        _daftar.update { daftar -> daftar.map { it.copy(sudahDibeli = true) } }
    }

    /** Menghapus barang, lalu mengembalikan posisinya supaya bisa diurungkan. */
    fun hapus(barang: Barang): Int {
        val posisi = _daftar.value.indexOfFirst { it.id == barang.id }
        _daftar.update { daftar -> daftar.filter { it.id != barang.id } }
        return posisi
    }

    fun kembalikan(barang: Barang, posisi: Int) {
        _daftar.update { daftar ->
            if (posisi < 0 || daftar.any { it.id == barang.id }) return@update daftar
            daftar.toMutableList().apply { add(posisi.coerceAtMost(size), barang) }
        }
    }

    fun hapusSemua() {
        _daftar.value = emptyList()
    }
}
