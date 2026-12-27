package id.belajarandroid.tugas

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class TugasRepositoryTest {
    private var sekarang = 1_000L
    private val dao = TugasDaoPalsu()
    private val pengingat = PengingatPalsu()
    private val repository = TugasRepositoryLokal(dao, pengingat) { sekarang }

    @Test
    fun alarmMengikutiTugasnya() = runTest {
        repository.simpan(Tugas(judul = "Bayar listrik", tenggat = 5_000))
        assertEquals(mapOf(1L to 5_000L), pengingat.terpasang)

        repository.simpan(dao.ambil(1)!!.copy(tenggat = 9_000))
        assertEquals(mapOf(1L to 9_000L), pengingat.terpasang)

        repository.ubahSelesai(1, selesai = true)
        assertEquals(emptyMap<Long, Long>(), pengingat.terpasang)

        repository.ubahSelesai(1, selesai = false)
        assertEquals(mapOf(1L to 9_000L), pengingat.terpasang)

        repository.hapus(dao.ambil(1)!!)
        assertEquals(emptyMap<Long, Long>(), pengingat.terpasang)
    }

    @Test
    fun setiapTenggatHanyaDiingatkanSekali() = runTest {
        repository.simpan(Tugas(judul = "Bayar listrik", tenggat = 5_000))
        assertNull("belum waktunya", repository.tandaiDiingatkan(1))

        sekarang = 5_000
        assertNotNull(repository.tandaiDiingatkan(1))
        assertNull("sudah pernah", repository.tandaiDiingatkan(1))
    }

    @Test
    fun setelahHpMenyalaHanyaYangPerluDipasangLagi() = runTest {
        repository.simpan(Tugas(judul = "nanti", tenggat = 5_000))
        repository.simpan(Tugas(judul = "terlewat saat HP mati", tenggat = 2_000))
        repository.simpan(Tugas(judul = "selesai", tenggat = 5_000, selesai = true))
        repository.simpan(Tugas(judul = "sudah", tenggat = 500, diingatkan = true))
        repository.simpan(Tugas(judul = "tanpa tenggat"))
        pengingat.terpasang.clear() // HP dimatikan
        sekarang = 3_000

        repository.pasangUlangPengingat()
        assertEquals(mapOf(1L to 5_000L, 2L to 2_000L), pengingat.terpasang)
    }

    @Test
    fun melepasCentangTidakMengingatkanTenggatLama() = runTest {
        repository.simpan(Tugas(judul = "Bayar listrik", tenggat = 5_000))
        repository.ubahSelesai(1, selesai = true)
        sekarang = 6_000

        repository.ubahSelesai(1, selesai = false)
        assertEquals(emptyMap<Long, Long>(), pengingat.terpasang)
    }
}
