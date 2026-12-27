package id.belajarandroid.album

import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

interface AlbumRepository {
    val semua: Flow<List<Foto>>

    /** false kalau gambarnya tidak bisa dibaca atau disimpan. */
    suspend fun tambah(sumber: String): Boolean
    suspend fun ubahKeterangan(id: String, keterangan: String)
    suspend fun ubahFavorit(id: String)

    /** Filenya belum dihapus, supaya masih bisa dikembalikan. */
    suspend fun hapus(foto: Foto)
    suspend fun kembalikan(foto: Foto)

    /** Menghapus file yang tidak lagi tercatat di database. */
    suspend fun bersihkan()
}

@Singleton
class AlbumRepositoryLokal @Inject constructor(
    private val dao: FotoDao,
    private val berkas: BerkasFoto,
    private val jam: Jam
) : AlbumRepository {
    /** Mencegah bersihkan() menghapus file yang belum sempat dicatat oleh tambah(). */
    private val kunci = Mutex()

    override val semua: Flow<List<Foto>> = dao.semua()

    override suspend fun tambah(sumber: String): Boolean = kunci.withLock {
        val id = UUID.randomUUID().toString()
        // File dulu, baru catatannya. Database tidak pernah menunjuk ke file yang tidak ada.
        val berhasil = berkas.simpan(id, sumber)
        if (berhasil) dao.tambah(Foto(id = id, ditambahkan = jam.sekarang()))
        berhasil
    }

    override suspend fun ubahKeterangan(id: String, keterangan: String) =
        dao.ubahKeterangan(id, keterangan.trim())

    override suspend fun ubahFavorit(id: String) = dao.ubahFavorit(id)

    override suspend fun hapus(foto: Foto) = dao.hapus(foto.id)

    override suspend fun kembalikan(foto: Foto) = dao.tambah(foto)

    override suspend fun bersihkan() = kunci.withLock {
        berkas.hapusSelain(dao.semuaId().toSet())
    }
}
