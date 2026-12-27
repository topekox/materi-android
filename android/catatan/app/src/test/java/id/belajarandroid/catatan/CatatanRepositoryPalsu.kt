package id.belajarandroid.catatan

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update

/** Pengganti untuk test: datanya hanya disimpan di memori. */
class CatatanRepositoryPalsu : CatatanRepository {
    val isi = MutableStateFlow(emptyMap<String, Catatan>())
    var banyakSimpan = 0
        private set

    override val urutan = MutableStateFlow(Urutan.TERBARU)

    override fun cari(kata: String): Flow<List<Catatan>> = combine(isi, urutan) { isi, urutan ->
        isi.values
            .filter { it.judul.contains(kata, true) || it.isi.contains(kata, true) }
            .urutkan(urutan)
    }

    override suspend fun ambil(id: String): Catatan? = isi.value[id]

    override suspend fun simpan(catatan: Catatan) {
        delay(100) // penyimpanan sungguhan juga butuh waktu
        banyakSimpan++
        isi.update { it + (catatan.id to catatan) }
    }

    override suspend fun ubahSematan(id: String) = isi.update { isi ->
        val catatan = isi.getValue(id)
        isi + (id to catatan.copy(disematkan = !catatan.disematkan))
    }

    override suspend fun hapus(catatan: Catatan) = isi.update { it - catatan.id }

    override suspend fun ubahUrutan(urutan: Urutan) {
        this.urutan.value = urutan
    }
}
