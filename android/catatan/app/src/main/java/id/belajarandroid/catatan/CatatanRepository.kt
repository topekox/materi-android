package id.belajarandroid.catatan

import kotlinx.coroutines.flow.Flow

enum class Urutan(val nama: String) {
    TERBARU("Terakhir diubah"),
    JUDUL("Judul A–Z")
}

interface CatatanRepository {
    val urutan: Flow<Urutan>

    /** Catatan yang disematkan selalu di atas, sisanya mengikuti [urutan]. */
    fun cari(kata: String): Flow<List<Catatan>>

    suspend fun ambil(id: String): Catatan?
    suspend fun simpan(catatan: Catatan)
    suspend fun ubahSematan(id: String)
    suspend fun hapus(catatan: Catatan)
    suspend fun ubahUrutan(urutan: Urutan)
}

fun List<Catatan>.urutkan(urutan: Urutan): List<Catatan> {
    val sematanDulu = compareByDescending<Catatan> { it.disematkan }
    return sortedWith(
        when (urutan) {
            Urutan.TERBARU -> sematanDulu.thenByDescending { it.diubah }
            Urutan.JUDUL -> sematanDulu.thenBy(String.CASE_INSENSITIVE_ORDER) { it.judul }
        }
    )
}
