package id.belajarandroid.gempa

import java.io.IOException
import kotlinx.serialization.SerializationException
import retrofit2.HttpException

sealed interface Hasil {
    data object Berhasil : Hasil
    data class Gagal(val pesan: String) : Hasil
}

suspend fun coba(aksi: suspend () -> Unit): Hasil = try {
    aksi()
    Hasil.Berhasil
} catch (e: HttpException) {
    Hasil.Gagal("BMKG sedang tidak bisa menjawab (kode ${e.code()}).")
} catch (_: SerializationException) {
    Hasil.Gagal("Bentuk data BMKG tidak dikenali.")
} catch (_: IOException) {
    Hasil.Gagal("Tidak ada koneksi internet.")
}
