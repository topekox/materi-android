package id.belajarandroid.kalkulator

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

private const val KUNCI_EKSPRESI = "ekspresi"
private const val KUNCI_SELESAI = "selesai"
private const val KUNCI_RIWAYAT = "riwayat"

class KalkulatorViewModel(private val simpanan: SavedStateHandle) : ViewModel() {
    private val _keadaan = MutableStateFlow(
        Kalkulator(
            ekspresi = simpanan[KUNCI_EKSPRESI] ?: "",
            selesai = simpanan[KUNCI_SELESAI] ?: false,
            riwayat = simpanan.get<ArrayList<String>>(KUNCI_RIWAYAT).orEmpty()
        )
    )
    val keadaan: StateFlow<Kalkulator> = _keadaan.asStateFlow()

    fun tekan(tombol: Tombol) {
        val baru = _keadaan.value.tekan(tombol)
        _keadaan.value = baru
        simpanan[KUNCI_EKSPRESI] = baru.ekspresi
        simpanan[KUNCI_SELESAI] = baru.selesai
        simpanan[KUNCI_RIWAYAT] = ArrayList(baru.riwayat)
    }
}
