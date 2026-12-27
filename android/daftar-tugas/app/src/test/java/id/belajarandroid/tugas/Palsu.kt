package id.belajarandroid.tugas

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/** Pengganti Room untuk test: datanya hanya disimpan di memori. */
class TugasDaoPalsu : TugasDao {
    val isi = MutableStateFlow(emptyMap<Long, Tugas>())

    override fun semua(): Flow<List<Tugas>> = isi.map { it.values.toList() }

    override suspend fun ambil(id: Long): Tugas? = isi.value[id]

    override suspend fun perluDiingatkan(): List<Tugas> =
        isi.value.values.filter { it.perluDiingatkan }

    override suspend fun tandaiDiingatkan(id: Long, sekarang: Long): Int {
        val tugas = isi.value[id] ?: return 0
        if (!tugas.perluDiingatkan || tugas.tenggat!! > sekarang) return 0
        isi.update { it + (id to tugas.copy(diingatkan = true)) }
        return 1
    }

    override suspend fun simpan(tugas: Tugas): Long {
        val baru = tugas.id == 0L
        val id = if (baru) (isi.value.keys.maxOrNull() ?: 0) + 1 else tugas.id
        isi.update { it + (id to tugas.copy(id = id)) }
        return if (baru) id else -1
    }

    override suspend fun hapus(tugas: Tugas) = isi.update { it - tugas.id }
}

/** Mencatat alarm yang sedang terpasang: id tugas dan waktunya. */
class PengingatPalsu : Pengingat {
    val terpasang = mutableMapOf<Long, Long>()

    override fun pasang(id: Long, waktu: Long) {
        terpasang[id] = waktu
    }

    override fun batalkan(id: Long) {
        terpasang -= id
    }
}
