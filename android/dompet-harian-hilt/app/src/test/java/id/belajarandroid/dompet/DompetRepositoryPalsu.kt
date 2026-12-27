package id.belajarandroid.dompet

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/** Pengganti untuk test: datanya hanya disimpan di memori. */
class DompetRepositoryPalsu : DompetRepository {
    private val namaKategori = mapOf(1 to "Makanan", 2 to "Transportasi")
    private val isi = MutableStateFlow(emptyMap<Int, Pengeluaran>())
    private val anggaran = MutableStateFlow(0L)

    override val kategori: Flow<List<KategoriDenganTotal>> = isi.map { isi ->
        namaKategori.map { (id, nama) ->
            val total = isi.values.filter { it.kategoriId == id }.sumOf { it.jumlah }
            KategoriDenganTotal(id, nama, total)
        }
    }

    override val ringkasan: Flow<Ringkasan> = combine(isi, anggaran) { isi, anggaran ->
        Ringkasan(isi.values.sumOf { it.jumlah }, anggaran)
    }

    override fun cari(kata: String, kategoriId: Int?): Flow<List<PengeluaranLengkap>> =
        isi.map { isi ->
            isi.values
                .filter { it.nama.contains(kata, ignoreCase = true) }
                .filter { kategoriId == null || it.kategoriId == kategoriId }
                .sortedByDescending { it.waktu }
                .map {
                    val nama = namaKategori.getValue(it.kategoriId)
                    PengeluaranLengkap(it, Kategori(it.kategoriId, nama))
                }
        }

    override suspend fun simpan(pengeluaran: Pengeluaran) = isi.update { isi ->
        val id = if (pengeluaran.id != 0) pengeluaran.id else (isi.keys.maxOrNull() ?: 0) + 1
        isi + (id to pengeluaran.copy(id = id))
    }

    override suspend fun hapus(pengeluaran: Pengeluaran) = isi.update { it - pengeluaran.id }

    override suspend fun ubahAnggaran(jumlah: Long) {
        anggaran.value = jumlah
    }
}
