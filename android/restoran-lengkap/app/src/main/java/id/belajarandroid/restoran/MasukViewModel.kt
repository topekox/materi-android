package id.belajarandroid.restoran

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

const val PANJANG_PIN = 6

@HiltViewModel
class MasukViewModel @Inject constructor(
    private val petugas: PetugasRepository
) : ViewModel() {
    val keadaan: StateFlow<KeadaanSesi> = petugas.keadaan

    var pin by mutableStateOf("")
        private set
    var mengirim by mutableStateOf(false)
        private set
    var masalah by mutableStateOf<String?>(null)
        private set

    fun ubahPin(baru: String) {
        pin = baru.filter { it.isDigit() }.take(PANJANG_PIN)
        masalah = null
    }

    fun masuk() {
        if (mengirim || pin.length < PANJANG_PIN) return
        mengirim = true
        viewModelScope.launch {
            masalah = petugas.masuk(pin).masalah()
            pin = ""
            mengirim = false
        }
    }

    fun keluar() {
        petugas.keluar()
    }
}
