package id.belajarandroid.album

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class FotoDaoPalsu : FotoDao {
    val isi = MutableStateFlow(emptyMap<String, Foto>())

    override fun semua(): Flow<List<Foto>> =
        isi.map { isi -> isi.values.sortedByDescending { it.ditambahkan } }

    override suspend fun semuaId(): List<String> = isi.value.keys.toList()
    override suspend fun tambah(foto: Foto) = isi.update { it + (foto.id to foto) }

    override suspend fun ubahKeterangan(id: String, keterangan: String) =
        ubah(id) { it.copy(keterangan = keterangan) }

    override suspend fun ubahFavorit(id: String) = ubah(id) { it.copy(favorit = !it.favorit) }
    override suspend fun hapus(id: String) = isi.update { it - id }

    private fun ubah(id: String, aksi: (Foto) -> Foto) =
        isi.update { it + (id to aksi(it.getValue(id))) }
}

/** Pengganti folder foto. Sumber yang berisi "rusak" selalu gagal. */
class BerkasFotoPalsu : BerkasFoto {
    val file = mutableSetOf<String>()

    /** Kalau diisi, simpan() menunggu setelah filenya ditulis. */
    var tahan: CompletableDeferred<Unit>? = null

    override suspend fun simpan(id: String, sumber: String): Boolean {
        if ("rusak" in sumber) return false
        file += id
        tahan?.await()
        return true
    }

    override suspend fun hapusSelain(id: Set<String>) {
        file.retainAll(id)
    }
}
