package id.belajarandroid.kuis

import com.google.android.gms.tasks.Task
import com.google.firebase.Firebase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.Query
import com.google.firebase.database.ServerValue
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.database
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout

private const val JUMLAH_PERINGKAT = 10
private const val BATAS_TUNGGU = 10_000L

data class Skor(val uid: String, val nama: String, val nilai: Int, val waktu: Long)

/** Server tidak bisa dihubungi, atau menolak permintaan kita. */
class KuisException(penyebab: Throwable) : IOException(penyebab)

interface KuisRepository {
    /** Skor tertinggi lebih dulu. Mengalir lagi setiap kali ada yang memecahkan rekor. */
    val peringkat: Flow<List<Skor>>

    suspend fun ambilSoal(): List<Soal>

    /** Menyimpan [nilai] kalau lebih tinggi dari sebelumnya. Hasilnya skor terbaik pemain. */
    suspend fun simpanSkor(pemain: Pengguna, nilai: Int): Int
}

class FirebaseKuisRepository(database: FirebaseDatabase = Firebase.database) : KuisRepository {
    private val soal = database.getReference("kuis/soal")
    private val skor = database.getReference("kuis/skor")

    override val peringkat: Flow<List<Skor>> = skor.orderByChild("skor")
        .limitToLast(JUMLAH_PERINGKAT)
        .perubahan()
        .map { snapshot ->
            snapshot.children.mapNotNull { it.jadiSkor() }
                // Kalau nilainya sama, yang mencapainya lebih dulu ada di atas.
                .sortedWith(compareByDescending<Skor> { it.nilai }.thenBy { it.waktu })
        }

    override suspend fun ambilSoal(): List<Soal> =
        soal.get().tunggu().children.mapNotNull { it.jadiSoal() }

    override suspend fun simpanSkor(pemain: Pengguna, nilai: Int): Int {
        val milikku = skor.child(pemain.id)
        val terbaik = milikku.get().tunggu().jadiSkor()?.nilai
        if (terbaik != null && terbaik >= nilai) return terbaik

        val data = mapOf(
            "nama" to pemain.nama,
            "skor" to nilai,
            "waktu" to ServerValue.TIMESTAMP
        )
        milikku.setValue(data).tunggu()
        return nilai
    }
}

/** Tanpa batas waktu, Firebase menunggu sambungan selamanya. */
private suspend fun <T> Task<T>.tunggu(): T = try {
    withTimeout(BATAS_TUNGGU) { await() }
} catch (e: TimeoutCancellationException) {
    throw KuisException(e)
} catch (e: CancellationException) {
    throw e // Layarnya ditutup. Bukan kesalahan.
} catch (e: Exception) {
    throw KuisException(e)
}

/** Mengubah listener Firebase menjadi Flow. */
private fun Query.perubahan(): Flow<DataSnapshot> = callbackFlow {
    val listener = object : ValueEventListener {
        override fun onDataChange(snapshot: DataSnapshot) {
            trySend(snapshot)
        }

        override fun onCancelled(error: DatabaseError) {
            close(KuisException(error.toException()))
        }
    }
    addValueEventListener(listener)
    awaitClose { removeEventListener(listener) }
}

/** null kalau isinya tidak lengkap, supaya satu soal rusak tidak merusak kuisnya. */
private fun DataSnapshot.jadiSoal(): Soal? {
    val pilihan = child("pilihan").children.mapNotNull { it.value as? String }
    val kunci = (child("kunci").value as? Long)?.toInt() ?: return null
    if (pilihan.size < 2 || kunci !in pilihan.indices) return null

    return Soal(
        id = key ?: return null,
        pertanyaan = child("pertanyaan").value as? String ?: return null,
        pilihan = pilihan,
        kunci = kunci,
        penjelasan = child("penjelasan").value as? String ?: ""
    )
}

private fun DataSnapshot.jadiSkor(): Skor? {
    return Skor(
        uid = key ?: return null,
        nama = child("nama").value as? String ?: return null,
        nilai = (child("skor").value as? Long)?.toInt() ?: return null,
        waktu = child("waktu").value as? Long ?: return null
    )
}
