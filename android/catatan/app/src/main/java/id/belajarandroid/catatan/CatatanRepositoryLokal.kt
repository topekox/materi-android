package id.belajarandroid.catatan

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

/** Catatan disimpan di Room, pilihan urutan disimpan di DataStore. */
@Singleton
class CatatanRepositoryLokal @Inject constructor(
    private val dao: CatatanDao,
    private val dataStore: DataStore<Preferences>
) : CatatanRepository {
    override val urutan: Flow<Urutan> = dataStore.data.map { isi ->
        Urutan.entries.find { it.name == isi[URUTAN] } ?: Urutan.TERBARU
    }

    override fun cari(kata: String): Flow<List<Catatan>> =
        combine(dao.cari(kata.trim()), urutan) { daftar, urutan -> daftar.urutkan(urutan) }

    override suspend fun ambil(id: String): Catatan? = dao.ambil(id)

    override suspend fun simpan(catatan: Catatan) = dao.simpan(catatan)

    override suspend fun ubahSematan(id: String) = dao.ubahSematan(id)

    override suspend fun hapus(catatan: Catatan) = dao.hapus(catatan)

    override suspend fun ubahUrutan(urutan: Urutan) {
        dataStore.edit { isi -> isi[URUTAN] = urutan.name }
    }

    private companion object {
        val URUTAN = stringPreferencesKey("urutan")
    }
}
