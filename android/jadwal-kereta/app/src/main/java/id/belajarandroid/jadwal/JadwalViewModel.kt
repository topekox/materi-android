package id.belajarandroid.jadwal

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class JadwalViewModel(private val simpanan: SavedStateHandle) : ViewModel() {
    private val saringan = simpanan.getStateFlow(SARINGAN, Saringan.SEMUA)
    private val favorit = simpanan.getStateFlow(FAVORIT, intArrayOf())

    val keadaan: Flow<KeadaanJadwal> = combine(saringan, favorit) { pilihan, id ->
        KeadaanJadwal(pilihan, saring(contohJadwal, pilihan, id.toSet()))
    }

    fun pilih(pilihan: Saringan) {
        simpanan[SARINGAN] = pilihan
    }

    fun gantiFavorit(id: Int) {
        val lama = favorit.value.toSet()
        simpanan[FAVORIT] = (if (id in lama) lama - id else lama + id).toIntArray()
    }

    private companion object {
        const val SARINGAN = "saringan"
        const val FAVORIT = "favorit"
    }
}
