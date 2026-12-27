package id.belajarandroid.kuis

const val JUMLAH_SOAL = 10
const val DETIK_PER_SOAL = 15

private const val NILAI_BENAR = 100
private const val BONUS_PER_DETIK = 5

/** [pilihan] bernilai null kalau waktunya habis. */
data class Jawaban(val pilihan: Int?, val nilai: Int)

/** Satu ronde kuis. Semua aturan mainnya ada di sini, tanpa Android dan tanpa Firebase. */
data class Permainan(
    val soal: List<Soal>,
    val jawaban: List<Jawaban> = emptyList(),
    val nomor: Int = 0
) {
    val soalSekarang: Soal? get() = soal.getOrNull(nomor)

    /** null kalau soal yang sekarang belum dijawab. */
    val jawabanSekarang: Jawaban? get() = jawaban.getOrNull(nomor)
    val selesai: Boolean get() = nomor >= soal.size
    val skor: Int get() = jawaban.sumOf { it.nilai }
    val jumlahBenar: Int get() = jawaban.count { it.nilai > 0 }

    fun jawab(pilihan: Int?, sisaDetik: Int): Permainan {
        val soal = soalSekarang ?: return this
        if (jawabanSekarang != null) return this // Ketukan kedua diabaikan.

        val nilai = if (pilihan == soal.kunci) NILAI_BENAR + BONUS_PER_DETIK * sisaDetik else 0
        return copy(jawaban = jawaban + Jawaban(pilihan, nilai))
    }

    fun lanjut(): Permainan = if (jawabanSekarang == null) this else copy(nomor = nomor + 1)
}
