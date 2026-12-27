package id.belajarandroid.bukutamu

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.google.firebase.FirebaseException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class KeadaanKoneksi { BELUM_DIPERIKSA, MEMERIKSA, TERHUBUNG, GAGAL }

class KoneksiViewModel(private val hubungi: suspend () -> Unit) : ViewModel() {
    private val _keadaan = MutableStateFlow(KeadaanKoneksi.BELUM_DIPERIKSA)
    val keadaan: StateFlow<KeadaanKoneksi> = _keadaan.asStateFlow()

    fun periksa() {
        if (_keadaan.value == KeadaanKoneksi.MEMERIKSA) return

        _keadaan.value = KeadaanKoneksi.MEMERIKSA
        viewModelScope.launch {
            _keadaan.value = try {
                hubungi()
                KeadaanKoneksi.TERHUBUNG
            } catch (e: FirebaseException) {
                Log.w("BukuTamu", "Firebase tidak bisa dihubungi", e)
                KeadaanKoneksi.GAGAL
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { KoneksiViewModel(hubungi = { hubungiFirebase() }) }
        }
    }
}
