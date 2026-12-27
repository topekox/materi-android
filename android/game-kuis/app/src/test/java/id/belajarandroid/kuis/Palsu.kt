package id.belajarandroid.kuis

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow

/** Pilihan "benar" selalu ada di nomor 1 sebelum diacak. */
fun soalUji(id: Int) = Soal(
    id = "s$id",
    pertanyaan = "Pertanyaan $id",
    pilihan = listOf("a", "benar", "b", "c"),
    kunci = 1,
    penjelasan = ""
)

class AkunRepositoryPalsu : AkunRepository {
    override val pengguna = MutableStateFlow<Pengguna?>(Pengguna("1", "Ani", "ani@example.com"))

    override suspend fun daftar(nama: String, email: String, sandi: String) = Unit
    override suspend fun masuk(email: String, sandi: String) = Unit
    override suspend fun kirimResetSandi(email: String) = Unit
    override fun keluar() {
        pengguna.value = null
    }
}

class KuisRepositoryPalsu : KuisRepository {
    var soal = List(20) { soalUji(it) }
    var terputus = false
    var terbaik = 0
    var tahanSimpan: CompletableDeferred<Unit>? = null
    val daftarSkor = MutableStateFlow(emptyList<Skor>())

    override val peringkat: Flow<List<Skor>> = flow {
        periksa()
        daftarSkor.collect { emit(it) }
    }

    override suspend fun ambilSoal(): List<Soal> {
        periksa()
        return soal
    }

    override suspend fun simpanSkor(pemain: Pengguna, nilai: Int): Int {
        periksa()
        tahanSimpan?.await()
        terbaik = maxOf(terbaik, nilai)
        return terbaik
    }

    private fun periksa() {
        if (terputus) throw KuisException(Exception("terputus"))
    }
}
