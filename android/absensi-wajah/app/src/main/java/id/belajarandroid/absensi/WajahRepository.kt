package id.belajarandroid.absensi

import java.security.GeneralSecurityException
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Satu-satunya tempat yang membaca dan menulis data wajah. */
class WajahRepository @Inject constructor(private val dao: AbsensiDao, private val brankas: Brankas) {
    suspend fun simpan(idKaryawan: Long, ciri: FloatArray, disetujui: Long) = withContext(Dispatchers.IO) {
        dao.simpanWajah(DataWajah(idKaryawan, brankas.kunci(ciri), disetujui))
    }

    suspend fun semua(): List<WajahTerdaftar> = withContext(Dispatchers.IO) {
        dao.semuaWajah().mapNotNull {
            try {
                WajahTerdaftar(it.idKaryawan, brankas.buka(it.sandi))
            } catch (_: GeneralSecurityException) {
                // Kuncinya sudah tidak ada. Orang ini perlu mendaftar ulang.
                null
            }
        }
    }
}
