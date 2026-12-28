package id.belajarandroid.gempa

import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.SerializationException

class GempaRepository @Inject constructor(
    private val layanan: LayananBmkg,
    private val dao: GempaDao
) {
    fun gempa(jenis: Jenis): Flow<List<Gempa>> = dao.gempa(jenis)

    fun pembaruan(jenis: Jenis): Flow<Pembaruan?> = dao.pembaruan(jenis)

    suspend fun segarkan(jenis: Jenis): Hasil = coba {
        val gempa = layanan.gempa(jenis.alamat).info.gempa.mapNotNull { it.keGempa(jenis) }
        // Jangan menghapus data lama kalau tidak ada satu pun yang bisa dibaca.
        if (gempa.isEmpty()) throw SerializationException("Tidak ada gempa yang bisa dibaca")
        dao.ganti(gempa, Pembaruan(jenis, System.currentTimeMillis()))
    }
}
