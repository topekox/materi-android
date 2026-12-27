package id.belajarandroid.tiket

import java.io.Serializable
import java.util.Locale

const val MAKS_TIKET = 4
const val HARGA_BAGASI = 25_000

enum class Kelas(val harga: Int) {
    EKONOMI(120_000),
    BISNIS(200_000),
    EKSEKUTIF(310_000)
}

// Serializable supaya bisa disimpan di SavedStateHandle.
data class Pesanan(
    val nama: String = "",
    val tujuan: String = "",
    val kelas: Kelas = Kelas.EKONOMI,
    val jumlah: Int = 1,
    val bagasi: Boolean = false
) : Serializable {
    val total: Int
        get() = (kelas.harga + if (bagasi) HARGA_BAGASI else 0) * jumlah
}

fun rupiah(nilai: Int): String = "Rp" + String.format(Locale.forLanguageTag("id-ID"), "%,d", nilai)
