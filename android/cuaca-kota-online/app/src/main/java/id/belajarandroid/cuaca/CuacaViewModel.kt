package id.belajarandroid.cuaca

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import retrofit2.HttpException

/** Daftar kosong tanpa kesalahan berarti datanya masih diambil. */
data class KeadaanCuaca(val daftar: List<Cuaca> = emptyList(), val kesalahan: String? = null)

class CuacaViewModel(private val repository: CuacaRepository) : ViewModel() {
    private val _keadaan = MutableStateFlow(KeadaanCuaca())
    val keadaan: StateFlow<KeadaanCuaca> = _keadaan.asStateFlow()

    init {
        ambil()
    }

    fun ambil() {
        _keadaan.value = KeadaanCuaca()
        viewModelScope.launch {
            _keadaan.value = try {
                KeadaanCuaca(daftar = repository.ambilCuaca())
            } catch (e: IOException) {
                gagal("Tidak bisa terhubung. Periksa internet, lalu coba lagi.", e)
            } catch (e: HttpException) {
                gagal("Server menolak permintaan (kode ${e.code()}).", e)
            } catch (e: SerializationException) {
                gagal("Jawaban server tidak dikenali.", e)
            }
        }
    }

    private fun gagal(pesan: String, penyebab: Exception): KeadaanCuaca {
        Log.w("Cuaca", pesan, penyebab)
        return KeadaanCuaca(kesalahan = pesan)
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { CuacaViewModel(CuacaRepositoryOnline(layananCuaca)) }
        }
    }
}
