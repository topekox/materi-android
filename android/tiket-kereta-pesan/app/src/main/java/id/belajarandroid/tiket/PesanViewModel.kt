package id.belajarandroid.tiket

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.StateFlow

class PesanViewModel(private val simpanan: SavedStateHandle) : ViewModel() {
    val pesanan: StateFlow<Pesanan> = simpanan.getStateFlow(KUNCI, Pesanan())

    fun ubahNama(nama: String) = ubah { copy(nama = nama) }

    fun pilihTujuan(tujuan: String) = ubah { copy(tujuan = tujuan) }

    fun pilihKelas(kelas: Kelas) = ubah { copy(kelas = kelas) }

    fun aturBagasi(bagasi: Boolean) = ubah { copy(bagasi = bagasi) }

    fun tambah() = ubah { copy(jumlah = (jumlah + 1).coerceAtMost(MAKS_TIKET)) }

    fun kurangi() = ubah { copy(jumlah = (jumlah - 1).coerceAtLeast(1)) }

    private fun ubah(perubahan: Pesanan.() -> Pesanan) {
        simpanan[KUNCI] = pesanan.value.perubahan()
    }

    private companion object {
        const val KUNCI = "pesanan"
    }
}
