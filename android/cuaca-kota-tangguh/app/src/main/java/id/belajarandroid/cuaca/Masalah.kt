package id.belajarandroid.cuaca

import java.io.IOException
import kotlinx.coroutines.delay
import kotlinx.serialization.SerializationException
import retrofit2.HttpException

enum class Masalah(val pesan: String) {
    INTERNET("Tidak bisa terhubung. Periksa internet."),
    SERVER("Layanan cuaca sedang bermasalah. Coba beberapa saat lagi."),
    TERLALU_SERING("Terlalu banyak permintaan. Tunggu sebentar."),
    APLIKASI("Data cuaca tidak bisa dibaca. Coba perbarui aplikasi.")
}

/** null berarti kesalahan yang tidak kita kenal, jadi jangan disembunyikan. */
fun Exception.jadiMasalah(): Masalah? = when (this) {
    is IOException -> Masalah.INTERNET
    is HttpException -> when (code()) {
        429 -> Masalah.TERLALU_SERING
        in 500..599 -> Masalah.SERVER
        else -> Masalah.APLIKASI
    }
    is SerializationException -> Masalah.APLIKASI
    else -> null
}

/** Hanya gangguan sementara yang diulang. Permintaan yang salah akan tetap salah. */
private fun Exception.sementara(): Boolean =
    jadiMasalah() == Masalah.INTERNET || jadiMasalah() == Masalah.SERVER

/** Menjalankan [aksi] sampai [kali] kali, dengan [jeda] yang makin lama makin panjang. */
suspend fun <T> denganUlang(kali: Int = 3, jeda: Long = 1_000, aksi: suspend () -> T): T {
    var tunggu = jeda
    repeat(kali - 1) {
        try {
            return aksi()
        } catch (e: Exception) {
            if (!e.sementara()) throw e
        }
        delay(tunggu)
        tunggu *= 2
    }
    return aksi()
}
