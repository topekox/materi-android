package id.belajarandroid.cuaca

import kotlinx.coroutines.flow.Flow

interface CuacaRepository {
    /** Data terakhir yang tersimpan di HP. Kosong kalau belum pernah berhasil mengambil. */
    val cuaca: Flow<List<Cuaca>>

    /** Mengambil data baru. Tanpa [paksa], hanya kalau yang tersimpan sudah lama. */
    suspend fun segarkan(paksa: Boolean)
}

class CuacaRepositoryTersimpan(
    private val layanan: LayananCuaca,
    private val dao: CuacaDao,
    private val sekarang: () -> Long = System::currentTimeMillis
) : CuacaRepository {
    override val cuaca: Flow<List<Cuaca>> = dao.semua()

    override suspend fun segarkan(paksa: Boolean) {
        if (!paksa && masihBaru()) return

        val jawaban = denganUlang {
            layanan.ambil(
                lintang = semuaKota.joinToString(",") { it.lintang.toString() },
                bujur = semuaKota.joinToString(",") { it.bujur.toString() }
            )
        }
        val waktu = sekarang()
        dao.simpan(semuaKota.zip(jawaban) { kota, isi -> isi.jadiCuaca(kota, waktu) })
    }

    private suspend fun masihBaru(): Boolean {
        val diambil = dao.palingLama() ?: return false
        return sekarang() - diambil in 0 until BATAS_BARU
    }

    private companion object {
        /** Open-Meteo memperbarui cuaca saat ini setiap 15 menit. */
        const val BATAS_BARU = 15 * 60 * 1_000L
    }
}
