package id.belajarandroid.dompet

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import java.util.Calendar
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

/** Pengeluaran disimpan di Room, anggaran disimpan di DataStore. */
@Singleton
class DompetRepositoryLokal @Inject constructor(
    private val pengeluaranDao: PengeluaranDao,
    kategoriDao: KategoriDao,
    private val dataStore: DataStore<Preferences>,
    private val jam: Jam
) : DompetRepository {
    override val kategori: Flow<List<KategoriDenganTotal>> = kategoriDao.denganTotal()

    private val anggaran: Flow<Long> = dataStore.data.map { it[ANGGARAN] ?: 0 }

    // Awal bulan dihitung ulang setiap kali mulai dibaca.
    @OptIn(ExperimentalCoroutinesApi::class)
    private val terpakaiBulanIni: Flow<Long> = flow { emit(awalBulan(jam.sekarang())) }
        .flatMapLatest { sejak -> pengeluaranDao.totalSejak(sejak) }

    override val ringkasan: Flow<Ringkasan> =
        combine(terpakaiBulanIni, anggaran) { terpakai, anggaran -> Ringkasan(terpakai, anggaran) }

    override fun cari(kata: String, kategoriId: Int?): Flow<List<PengeluaranLengkap>> =
        pengeluaranDao.cari(kata.trim(), kategoriId)

    override suspend fun simpan(pengeluaran: Pengeluaran) = pengeluaranDao.simpan(pengeluaran)

    override suspend fun hapus(pengeluaran: Pengeluaran) = pengeluaranDao.hapus(pengeluaran)

    override suspend fun ubahAnggaran(jumlah: Long) {
        dataStore.edit { isi -> isi[ANGGARAN] = jumlah }
    }

    private companion object {
        val ANGGARAN = longPreferencesKey("anggaran")
    }
}

fun awalBulan(waktu: Long): Long = Calendar.getInstance().apply {
    timeInMillis = waktu
    set(Calendar.DAY_OF_MONTH, 1)
    set(Calendar.HOUR_OF_DAY, 0)
    set(Calendar.MINUTE, 0)
    set(Calendar.SECOND, 0)
    set(Calendar.MILLISECOND, 0)
}.timeInMillis
