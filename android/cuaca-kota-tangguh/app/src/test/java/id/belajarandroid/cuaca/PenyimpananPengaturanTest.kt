package id.belajarandroid.cuaca

import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class PenyimpananPengaturanTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val file by lazy { File(folder.root, "uji.preferences_pb") }

    /** Membuka DataStore, menjalankan [isi], lalu menutupnya seperti aplikasi yang ditutup. */
    private fun buka(isi: suspend (DataStore<Preferences>) -> Unit) = runBlocking {
        val pekerjaan = Job()
        isi(
            PreferenceDataStoreFactory.create(
                corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
                scope = CoroutineScope(Dispatchers.IO + pekerjaan),
                produceFile = { file }
            )
        )
        pekerjaan.cancelAndJoin()
    }

    @Test
    fun nilaiAwalDipakaiSaatKosong() = buka { dataStore ->
        assertEquals(Pengaturan(), PenyimpananPengaturan(dataStore).pengaturan.first())
    }

    @Test
    fun pilihanTetapAdaSetelahDibukaLagi() {
        buka { dataStore ->
            val penyimpanan = PenyimpananPengaturan(dataStore)
            penyimpanan.ubahTema(PilihanTema.GELAP)
            penyimpanan.ubahFahrenheit(true)
        }
        buka { dataStore ->
            assertEquals(
                Pengaturan(tema = PilihanTema.GELAP, fahrenheit = true),
                PenyimpananPengaturan(dataStore).pengaturan.first()
            )
        }
    }

    @Test
    fun temaTidakDikenalKembaliKeAwal() = buka { dataStore ->
        dataStore.edit { it[stringPreferencesKey("tema")] = "UNGU" }
        assertEquals(PilihanTema.SISTEM, PenyimpananPengaturan(dataStore).pengaturan.first().tema)
    }

    @Test
    fun fileRusakDigantiNilaiAwal() {
        file.writeBytes(byteArrayOf(9, 9, 9, 9))
        buka { dataStore ->
            assertEquals(Pengaturan(), PenyimpananPengaturan(dataStore).pengaturan.first())
        }
    }
}
