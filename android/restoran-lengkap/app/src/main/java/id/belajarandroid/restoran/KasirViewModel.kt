package id.belajarandroid.restoran

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Satu pembayaran yang sedang dikerjakan kasir, dari memasukkan uang sampai struk. */
data class ProsesBayar(
    val tagihan: Tagihan,
    val uang: Long = 0,
    val mengirim: Boolean = false,
    val belumPasti: Boolean = false,
    val masalah: String? = null,
    val struk: Struk? = null
) {
    val kembalian: Long get() = uang - tagihan.total
}

@HiltViewModel
class KasirViewModel @Inject constructor(
    private val petugas: PetugasRepository
) : ViewModel() {
    /** Pesanan yang belum lunas. null berarti server belum menjawab. */
    var pesanan by mutableStateOf<List<Pesanan>?>(null)
        private set
    var terhubung by mutableStateOf(true)
        private set
    var sibuk by mutableStateOf(false)
        private set
    var masalah by mutableStateOf<String?>(null)
        private set
    var proses by mutableStateOf<ProsesBayar?>(null)
        private set

    suspend fun pantau() {
        while (true) {
            segarkan()
            delay(JEDA_PANTAU)
        }
    }

    private suspend fun segarkan() {
        val hasil = petugas.pesanan(Status.BARU, Status.DIMASAK, Status.SIAP, Status.DIHIDANGKAN)
        terhubung = hasil != Hasil.TidakPasti
        if (hasil is Hasil.Berhasil) pesanan = hasil.data
    }

    fun hidangkan(pesanan: Pesanan) {
        if (sibuk) return
        sibuk = true
        viewModelScope.launch {
            masalah = petugas.ubahStatus(pesanan.id, Status.DIHIDANGKAN).masalah()
            segarkan()
            delay(JEDA_KETUK)
            sibuk = false
        }
    }

    fun mulaiBayar(tagihan: Tagihan) {
        proses = ProsesBayar(tagihan)
    }

    fun tutup() {
        proses = null
    }

    fun ubahUang(uang: Long) {
        proses = proses?.copy(uang = uang, masalah = null)
    }

    fun bayar() = kirim { lama ->
        when (val hasil = petugas.bayar(lama.tagihan, lama.uang)) {
            is Hasil.Berhasil -> lama.copy(struk = hasil.data)
            is Hasil.Ditolak -> lama.copy(masalah = hasil.pesan)
            Hasil.TidakPasti -> lama.copy(belumPasti = true)
        }
    }

    /** Jawaban pembayaran hilang. Tanya dulu ke server, jangan langsung membayar lagi. */
    fun periksa() = kirim { lama ->
        when (val hasil = petugas.sudahLunas(lama.tagihan)) {
            is Hasil.Berhasil -> if (hasil.data) {
                val tagihan = lama.tagihan
                lama.copy(struk = Struk(tagihan.meja, tagihan.total, lama.uang, lama.kembalian))
            } else {
                lama.copy(belumPasti = false, masalah = "Pembayaran belum tercatat. Silakan ulangi.")
            }
            is Hasil.Ditolak -> lama.copy(masalah = hasil.pesan)
            Hasil.TidakPasti -> lama
        }
    }

    private fun kirim(aksi: suspend (ProsesBayar) -> ProsesBayar) {
        val lama = proses?.takeIf { !it.mengirim } ?: return
        proses = lama.copy(mengirim = true, masalah = null)
        viewModelScope.launch {
            proses = aksi(lama.copy(masalah = null))
            segarkan()
        }
    }
}
