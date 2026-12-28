package id.belajarandroid.restoran

import javax.inject.Inject
import kotlinx.coroutines.flow.StateFlow

class PetugasRepository @Inject constructor(
    private val layanan: LayananPetugas,
    private val sesi: Sesi
) {
    val keadaan: StateFlow<KeadaanSesi> = sesi.keadaan

    suspend fun masuk(pin: String): Hasil<HasilMasuk> = panggil { layanan.masuk(Masuk(pin)) }.also {
        if (it is Hasil.Berhasil) sesi.mulai(it.data)
    }

    fun keluar() = sesi.akhiri()

    suspend fun pesanan(vararg status: Status): Hasil<List<Pesanan>> =
        denganToken { layanan.pesanan(status.joinToString(",") { it.name }) }

    suspend fun ubahStatus(id: String, tujuan: Status): Hasil<Pesanan> =
        denganToken { layanan.ubahStatus(id, UbahStatus(tujuan)) }

    suspend fun ubahMenu(id: Int, tersedia: Boolean): Hasil<Menu> =
        denganToken { layanan.ubahMenu(id, UbahMenu(tersedia)) }

    suspend fun bayar(tagihan: Tagihan, uang: Long): Hasil<Struk> =
        denganToken { layanan.bayar(Pembayaran(tagihan.meja, tagihan.pesanan.map { it.id }, uang)) }

    /** Setelah jawaban pembayaran hilang: apakah semua pesanannya sudah lunas di server? */
    suspend fun sudahLunas(tagihan: Tagihan): Hasil<Boolean> {
        val lunas = when (val hasil = pesanan(Status.LUNAS)) {
            is Hasil.Berhasil -> hasil.data.map { it.id }.toSet()
            is Hasil.Ditolak -> return hasil
            Hasil.TidakPasti -> return Hasil.TidakPasti
        }
        return Hasil.Berhasil(tagihan.pesanan.all { it.id in lunas })
    }

    private suspend fun <T> denganToken(aksi: suspend () -> T): Hasil<T> = panggil(aksi).also {
        // Server dinyalakan ulang, jadi semua token lama tidak berlaku lagi.
        if (it is Hasil.Ditolak && it.kode == 401) sesi.akhiri(habis = true)
    }
}
