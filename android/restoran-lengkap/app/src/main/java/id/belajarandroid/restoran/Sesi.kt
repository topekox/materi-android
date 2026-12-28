package id.belajarandroid.restoran

import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** [habis] berarti server menolak token yang tadinya berlaku. */
data class KeadaanSesi(val petugas: HasilMasuk? = null, val habis: Boolean = false)

/** Token hanya ada di memori: hilang saat aplikasinya ditutup sistem. */
@Singleton
class Sesi @Inject constructor() {
    private val _keadaan = MutableStateFlow(KeadaanSesi())
    val keadaan: StateFlow<KeadaanSesi> = _keadaan.asStateFlow()

    val token: String? get() = keadaan.value.petugas?.token

    fun mulai(petugas: HasilMasuk) {
        _keadaan.value = KeadaanSesi(petugas)
    }

    fun akhiri(habis: Boolean = false) {
        _keadaan.value = KeadaanSesi(habis = habis)
    }
}
