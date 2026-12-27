package id.belajarandroid.kuis

import kotlin.random.Random

data class Soal(
    val id: String,
    val pertanyaan: String,
    val pilihan: List<String>,
    /** Nomor pilihan yang benar, dimulai dari 0. */
    val kunci: Int,
    val penjelasan: String
)

/** Mengambil [jumlah] soal secara acak. Urutan pilihannya ikut diacak. */
fun List<Soal>.acak(jumlah: Int, random: Random = Random.Default): List<Soal> =
    shuffled(random).take(jumlah).map { soal ->
        val pilihan = soal.pilihan.shuffled(random)
        // Pilihannya pindah tempat, jadi nomor kuncinya harus dicari lagi.
        soal.copy(pilihan = pilihan, kunci = pilihan.indexOf(soal.pilihan[soal.kunci]))
    }
