package id.belajarandroid.absensi

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Hanya bagian absen yang ditiru. Aturan catat() memakai kode aslinya. */
class DaoPalsu : AbsensiDao {
    val semua = mutableListOf<Absen>()

    override fun hariIni(tanggal: String): Flow<List<Kehadiran>> = emptyFlow()
    override fun riwayat(tanggal: String): Flow<List<Kehadiran>> = emptyFlow()
    override suspend fun karyawan(id: Long): Karyawan? = null
    override suspend fun tambah(karyawan: Karyawan) = Unit
    override suspend fun ubahNama(id: Long, nama: String) = Unit
    override suspend fun sembunyikan(id: Long) = Unit
    override suspend fun absen(id: Long, tanggal: String) =
        semua.find { it.idKaryawan == id && it.tanggal == tanggal }
    override suspend fun tambah(absen: Absen) { semua += absen.copy(id = semua.size + 1L) }
    override suspend fun isiPulang(id: Long, waktu: Long) = semua.replaceAll {
        if (it.id == id) it.copy(pulang = waktu) else it
    }
}

class CatatTest {
    private val dao = DaoPalsu()

    @Test
    fun masukLaluPulangMenjadiSatuBaris() = runBlocking {
        assertTrue(dao.catat(1, Jenis.MASUK, "2026-12-28", 100))
        assertTrue(dao.catat(1, Jenis.PULANG, "2026-12-28", 200))
        assertEquals(listOf(Absen(1, 1, "2026-12-28", 100, 200)), dao.semua)
    }

    @Test
    fun absenGandaDitolak() = runBlocking {
        dao.catat(1, Jenis.MASUK, "2026-12-28", 100)
        assertFalse(dao.catat(1, Jenis.MASUK, "2026-12-28", 150))
        dao.catat(1, Jenis.PULANG, "2026-12-28", 200)
        assertFalse(dao.catat(1, Jenis.PULANG, "2026-12-28", 250))
        assertEquals(listOf(Absen(1, 1, "2026-12-28", 100, 200)), dao.semua)
    }

    @Test
    fun pulangSebelumMasukDitolak() = runBlocking {
        assertFalse(dao.catat(1, Jenis.PULANG, "2026-12-28", 100))
        assertTrue(dao.semua.isEmpty())
    }

    @Test
    fun hariBaruBolehMasukLagi() = runBlocking {
        dao.catat(1, Jenis.MASUK, "2026-12-28", 100)
        assertTrue(dao.catat(1, Jenis.MASUK, geserTanggal("2026-12-28", 1), 300))
        assertEquals("2027-01-01", geserTanggal("2026-12-31", 1))
    }
}
