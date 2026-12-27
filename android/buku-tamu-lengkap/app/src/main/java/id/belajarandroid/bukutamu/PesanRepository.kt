package id.belajarandroid.bukutamu

import com.google.firebase.Firebase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.Query
import com.google.firebase.database.ServerValue
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.database
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

private const val JUMLAH_PESAN = 100

data class Pesan(
    val id: String,
    val uid: String,
    val nama: String,
    val isi: String,
    val waktu: Long
)

interface PesanRepository {
    /** Pesan terbaru, dari yang paling lama. Mengalir lagi setiap kali ada perubahan. */
    val pesan: Flow<List<Pesan>>
    val tersambung: Flow<Boolean>

    suspend fun kirim(penulis: Pengguna, isi: String)
    suspend fun hapus(id: String)
    suspend fun hapusSemuaMilik(uid: String)
}

class FirebasePesanRepository(
    private val database: FirebaseDatabase = Firebase.database
) : PesanRepository {
    private val akar = database.getReference("pesan")

    override val pesan: Flow<List<Pesan>> = akar.orderByKey().limitToLast(JUMLAH_PESAN)
        .perubahan()
        .map { snapshot -> snapshot.children.mapNotNull { it.jadiPesan() } }

    override val tersambung: Flow<Boolean> = database.getReference(".info/connected")
        .perubahan()
        .map { it.value == true }

    override suspend fun kirim(penulis: Pengguna, isi: String) {
        val data = mapOf(
            "uid" to penulis.id,
            "nama" to penulis.nama,
            "isi" to isi,
            "waktu" to ServerValue.TIMESTAMP
        )
        akar.push().setValue(data).await()
    }

    override suspend fun hapus(id: String) {
        akar.child(id).removeValue().await()
    }

    override suspend fun hapusSemuaMilik(uid: String) {
        val milik = akar.orderByChild("uid").equalTo(uid).get().await()
        // Nilai null berarti hapus. Semuanya dikirim dalam satu permintaan.
        val perubahan = milik.children.associate { it.key.orEmpty() to null }
        if (perubahan.isNotEmpty()) akar.updateChildren(perubahan).await()
    }
}

/** Mengubah listener Firebase menjadi Flow. */
private fun Query.perubahan(): Flow<DataSnapshot> = callbackFlow {
    val listener = object : ValueEventListener {
        override fun onDataChange(snapshot: DataSnapshot) {
            trySend(snapshot)
        }

        override fun onCancelled(error: DatabaseError) {
            close(error.toException())
        }
    }
    addValueEventListener(listener)
    awaitClose { removeEventListener(listener) }
}

/** null kalau isinya tidak lengkap, supaya satu data rusak tidak merusak daftar. */
private fun DataSnapshot.jadiPesan(): Pesan? {
    return Pesan(
        id = key ?: return null,
        uid = child("uid").value as? String ?: return null,
        nama = child("nama").value as? String ?: return null,
        isi = child("isi").value as? String ?: return null,
        waktu = child("waktu").value as? Long ?: return null
    )
}
