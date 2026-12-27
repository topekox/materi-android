package id.belajarandroid.resep

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

private const val KUNCI_FAVORIT = "favorit"

class ResepViewModel(private val simpanan: SavedStateHandle) : ViewModel() {
    private val _favorit = MutableStateFlow(
        simpanan.get<ArrayList<Int>>(KUNCI_FAVORIT).orEmpty().toSet()
    )
    val favorit: StateFlow<Set<Int>> = _favorit.asStateFlow()

    fun ubahFavorit(resepId: Int) {
        val lama = _favorit.value
        val baru = if (resepId in lama) lama - resepId else lama + resepId
        _favorit.value = baru
        simpanan[KUNCI_FAVORIT] = ArrayList(baru)
    }
}
