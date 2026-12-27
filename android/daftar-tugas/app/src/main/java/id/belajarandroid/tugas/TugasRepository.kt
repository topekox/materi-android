package id.belajarandroid.tugas

import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

interface TugasRepository {
    val semua: Flow<List<Tugas>>

    suspend fun ambil(id: Long): Tugas?
    suspend fun simpan(tugas: Tugas)
    suspend fun ubahSelesai(id: Long, selesai: Boolean)
    suspend fun hapus(tugas: Tugas)

    /** Tugas yang harus diberitahukan sekarang, atau null kalau tidak perlu lagi. */
    suspend fun tandaiDiingatkan(id: Long): Tugas?
    suspend fun pasangUlangPengingat()
}

/** Satu-satunya tempat yang mengubah tugas, supaya alarmnya selalu ikut berubah. */
class TugasRepositoryLokal @Inject constructor(
    private val dao: TugasDao,
    private val pengingat: Pengingat,
    private val jam: Jam
) : TugasRepository {
    override val semua: Flow<List<Tugas>> = dao.semua()

    override suspend fun ambil(id: Long): Tugas? = dao.ambil(id)

    override suspend fun simpan(tugas: Tugas) {
        val idBaru = dao.simpan(tugas)
        aturPengingat(if (tugas.id == 0L) tugas.copy(id = idBaru) else tugas)
    }

    override suspend fun ubahSelesai(id: Long, selesai: Boolean) {
        val tugas = dao.ambil(id) ?: return
        // Tenggat yang sudah lewat tidak perlu diingatkan lagi saat centangnya dilepas.
        val lewat = tugas.tenggat != null && tugas.tenggat <= jam.sekarang()
        simpan(tugas.copy(selesai = selesai, diingatkan = tugas.diingatkan || lewat))
    }

    override suspend fun hapus(tugas: Tugas) {
        dao.hapus(tugas)
        pengingat.batalkan(tugas.id)
    }

    override suspend fun tandaiDiingatkan(id: Long): Tugas? =
        if (dao.tandaiDiingatkan(id, jam.sekarang()) == 1) dao.ambil(id) else null

    override suspend fun pasangUlangPengingat() {
        for (tugas in dao.perluDiingatkan()) {
            if (tugas.tenggat != null) pengingat.pasang(tugas.id, tugas.tenggat)
        }
    }

    private fun aturPengingat(tugas: Tugas) {
        pengingat.batalkan(tugas.id)
        if (tugas.perluDiingatkan && tugas.tenggat != null) {
            pengingat.pasang(tugas.id, tugas.tenggat)
        }
    }
}
