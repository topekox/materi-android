package id.belajarandroid.restoran

import java.io.IOException
import kotlinx.serialization.SerializationException
import retrofit2.HttpException

sealed interface Hasil<out T> {
    data class Berhasil<T>(val data: T) : Hasil<T>

    /** Server menjawab "tidak". Mengirim ulang permintaan yang sama tidak ada gunanya. */
    data class Ditolak(val kode: Int, val pesan: String) : Hasil<Nothing>

    /** Tidak ada jawaban yang bisa dibaca. Permintaannya mungkin sampai, mungkin tidak. */
    data object TidakPasti : Hasil<Nothing>
}

suspend fun <T> panggil(aksi: suspend () -> T): Hasil<T> = try {
    Hasil.Berhasil(aksi())
} catch (e: HttpException) {
    if (e.code() in 400..499) Hasil.Ditolak(e.code(), pesanServer(e)) else Hasil.TidakPasti
} catch (_: IOException) {
    Hasil.TidakPasti
} catch (_: SerializationException) {
    Hasil.TidakPasti
}

private fun pesanServer(e: HttpException): String = try {
    jsonRestoran.decodeFromString<Galat>(e.response()?.errorBody()?.string().orEmpty()).pesan
} catch (_: SerializationException) {
    "Permintaan ditolak (kode ${e.code()})"
}

/** Pesan untuk ditampilkan, atau null kalau berhasil. */
fun Hasil<*>.masalah(): String? = when (this) {
    is Hasil.Berhasil -> null
    is Hasil.Ditolak -> pesan
    Hasil.TidakPasti -> TIDAK_TERHUBUNG
}
