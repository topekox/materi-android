package id.belajarandroid.bukutamu

import com.google.firebase.Firebase
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageException
import com.google.firebase.storage.storage
import com.google.firebase.storage.storageMetadata
import kotlinx.coroutines.tasks.await

private const val UKURAN_MAKSIMAL = 1024L * 1024L
private const val BATAS_TUNGGU = 10_000L

interface FotoRepository {
    /** null berarti pengguna ini belum punya foto. */
    suspend fun ambil(uid: String): ByteArray?
    suspend fun unggah(uid: String, jpeg: ByteArray)
    suspend fun hapus(uid: String)
}

class FirebaseFotoRepository(
    private val storage: FirebaseStorage = Firebase.storage
) : FotoRepository {
    init {
        // Bawaannya bisa menunggu sampai 10 menit kalau internetnya mati.
        storage.maxUploadRetryTimeMillis = BATAS_TUNGGU
        storage.maxDownloadRetryTimeMillis = BATAS_TUNGGU
        storage.maxOperationRetryTimeMillis = BATAS_TUNGGU
    }

    override suspend fun ambil(uid: String): ByteArray? = try {
        file(uid).getBytes(UKURAN_MAKSIMAL).await()
    } catch (e: StorageException) {
        if (e.errorCode != StorageException.ERROR_OBJECT_NOT_FOUND) throw e
        null
    }

    override suspend fun unggah(uid: String, jpeg: ByteArray) {
        val keterangan = storageMetadata { contentType = "image/jpeg" }
        file(uid).putBytes(jpeg, keterangan).await()
    }

    override suspend fun hapus(uid: String) {
        file(uid).delete().await()
    }

    private fun file(uid: String) = storage.reference.child("foto/$uid/profil.jpg")
}
