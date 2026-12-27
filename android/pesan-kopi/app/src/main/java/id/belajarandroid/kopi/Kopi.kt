package id.belajarandroid.kopi

import androidx.annotation.StringRes
import java.io.Serializable
import java.util.Locale

enum class Minuman(@param:StringRes val nama: Int, val hargaDasar: Int) {
    KOPI_SUSU(R.string.kopi_susu, 18_000),
    KOPI_HITAM(R.string.kopi_hitam, 12_000),
    TEH_MELATI(R.string.teh_melati, 10_000),
    COKELAT(R.string.cokelat, 20_000)
}

enum class Ukuran(@param:StringRes val nama: Int, val tambahan: Int) {
    KECIL(R.string.kecil, 0),
    SEDANG(R.string.sedang, 4_000),
    BESAR(R.string.besar, 8_000)
}

// Serializable supaya bisa disimpan di SavedStateHandle.
data class Pilihan(val minuman: Minuman, val ukuran: Ukuran) : Serializable {
    val harga: Int get() = minuman.hargaDasar + ukuran.tambahan
}

fun rupiah(nilai: Int): String = "Rp" + String.format(Locale.forLanguageTag("id-ID"), "%,d", nilai)
