package id.belajarandroid.cuaca

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

data class Pengaturan(
    val tema: PilihanTema = PilihanTema.SISTEM,
    val warnaDinamis: Boolean = false,
    val fahrenheit: Boolean = false
)

// Satu file hanya boleh punya satu DataStore, jadi dibuat sekali di sini.
val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "pengaturan",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() }
)

class PenyimpananPengaturan(private val dataStore: DataStore<Preferences>) {
    val pengaturan: Flow<Pengaturan> = dataStore.data
        .catch { kesalahan ->
            // File tidak terbaca: pakai nilai awal. Kesalahan lain tetap diteruskan.
            if (kesalahan is IOException) emit(emptyPreferences()) else throw kesalahan
        }
        .map { isi ->
            Pengaturan(
                tema = PilihanTema.entries.find { it.name == isi[TEMA] } ?: PilihanTema.SISTEM,
                warnaDinamis = isi[WARNA_DINAMIS] ?: false,
                fahrenheit = isi[FAHRENHEIT] ?: false
            )
        }

    suspend fun ubahTema(tema: PilihanTema) {
        dataStore.edit { isi -> isi[TEMA] = tema.name }
    }

    suspend fun ubahWarnaDinamis(menyala: Boolean) {
        dataStore.edit { isi -> isi[WARNA_DINAMIS] = menyala }
    }

    suspend fun ubahFahrenheit(menyala: Boolean) {
        dataStore.edit { isi -> isi[FAHRENHEIT] = menyala }
    }

    private companion object {
        val TEMA = stringPreferencesKey("tema")
        val WARNA_DINAMIS = booleanPreferencesKey("warna_dinamis")
        val FAHRENHEIT = booleanPreferencesKey("fahrenheit")
    }
}
