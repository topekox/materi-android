package id.belajarandroid.kedai

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class KeranjangUiState(
    val daftar: List<Menu> = emptyList(),
    val pesanan: Map<Int, Int> = emptyMap(),
    val sedangMembayar: Boolean = false,
    val totalDibayar: Int? = null
) {
    val total: Int
        get() = daftar.sumOf { menu -> menu.harga * jumlah(menu) }

    fun jumlah(menu: Menu): Int = pesanan[menu.id] ?: 0
}

private const val KUNCI_PESANAN = "pesanan"

class KeranjangViewModel(private val simpanan: SavedStateHandle) : ViewModel() {
    private val _keadaan = MutableStateFlow(
        KeranjangUiState(
            daftar = contohMenu,
            pesanan = simpanan.get<HashMap<Int, Int>>(KUNCI_PESANAN) ?: emptyMap()
        )
    )
    val keadaan: StateFlow<KeranjangUiState> = _keadaan.asStateFlow()

    fun tambah(menu: Menu) {
        if (menu.tersedia) ubahJumlah(menu, _keadaan.value.jumlah(menu) + 1)
    }

    fun kurangi(menu: Menu) {
        ubahJumlah(menu, _keadaan.value.jumlah(menu) - 1)
    }

    fun kosongkan() {
        if (!_keadaan.value.sedangMembayar) gantiPesanan(emptyMap())
    }

    fun bayar() {
        val sekarang = _keadaan.value
        if (sekarang.sedangMembayar || sekarang.total == 0) return

        viewModelScope.launch {
            _keadaan.update { it.copy(sedangMembayar = true) }
            delay(5000) // berpura-pura menghubungi server
            gantiPesanan(emptyMap())
            _keadaan.update {
                it.copy(sedangMembayar = false, totalDibayar = sekarang.total)
            }
        }
    }

    private fun ubahJumlah(menu: Menu, jumlah: Int) {
        val sekarang = _keadaan.value
        if (sekarang.sedangMembayar) return

        if (jumlah > 0) {
            gantiPesanan(sekarang.pesanan + (menu.id to jumlah))
        } else {
            gantiPesanan(sekarang.pesanan - menu.id)
        }
    }

    private fun gantiPesanan(pesanan: Map<Int, Int>) {
        simpanan[KUNCI_PESANAN] = HashMap(pesanan)
        _keadaan.update { it.copy(pesanan = pesanan, totalDibayar = null) }
    }
}
