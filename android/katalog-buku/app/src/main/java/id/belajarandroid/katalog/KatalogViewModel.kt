package id.belajarandroid.katalog

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class KatalogUiState(
    val buku: List<Buku> = semuaBuku,
    val kategori: Kategori? = null,
    val urutanTerbalik: Boolean = false,
    val favorit: Set<Int> = emptySet()
) {
    val terlihat: List<Buku>
        get() {
            val hasil = buku
                .filter { kategori == null || it.kategori == kategori }
                .sortedBy { it.judul }
            return if (urutanTerbalik) hasil.reversed() else hasil
        }

    val perKategori: Map<Kategori, List<Buku>>
        get() = terlihat.groupBy { it.kategori }.toSortedMap()
}

class KatalogViewModel : ViewModel() {
    private val _keadaan = MutableStateFlow(KatalogUiState())
    val keadaan: StateFlow<KatalogUiState> = _keadaan.asStateFlow()

    fun pilihKategori(kategori: Kategori?) {
        _keadaan.update { it.copy(kategori = kategori) }
    }

    fun balikUrutan() {
        _keadaan.update { it.copy(urutanTerbalik = !it.urutanTerbalik) }
    }

    fun ubahFavorit(buku: Buku) {
        _keadaan.update {
            val favorit = if (buku.id in it.favorit) it.favorit - buku.id else it.favorit + buku.id
            it.copy(favorit = favorit)
        }
    }
}
