package id.belajarandroid.bukutamu

import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import com.google.android.gms.tasks.Task
import com.google.firebase.Firebase
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.messaging
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private const val TOPIK = "pengumuman"
private val AKTIF = booleanPreferencesKey("pengumuman_aktif")

val Context.simpanan: DataStore<Preferences> by preferencesDataStore(name = "pengaturan")

interface PengumumanRepository {
    val aktif: Flow<Boolean>

    suspend fun ubah(aktif: Boolean)

    /** Menyamakan langganan di server dengan pilihan yang tersimpan di HP. */
    suspend fun sinkronkan()
}

class FirebasePengumumanRepository(
    private val simpanan: DataStore<Preferences>,
    private val messaging: FirebaseMessaging = Firebase.messaging
) : PengumumanRepository {
    override val aktif: Flow<Boolean> = simpanan.data.map { it[AKTIF] ?: false }

    override suspend fun ubah(aktif: Boolean) {
        simpanan.edit { it[AKTIF] = aktif }
        // Tanpa internet, Firebase menyimpan permintaannya dan mencoba lagi nanti.
        if (aktif) {
            messaging.subscribeToTopic(TOPIK).catat("Berlangganan")
        } else {
            messaging.unsubscribeFromTopic(TOPIK).catat("Berhenti berlangganan")
        }
    }

    override suspend fun sinkronkan() {
        if (aktif.first()) messaging.subscribeToTopic(TOPIK).catat("Berlangganan")
    }

    private fun Task<Void>.catat(aksi: String) {
        addOnCompleteListener {
            if (it.isSuccessful) {
                Log.d("BukuTamu", "$aksi topik $TOPIK berhasil")
            } else {
                Log.w("BukuTamu", "$aksi topik $TOPIK gagal", it.exception)
            }
        }
    }
}
