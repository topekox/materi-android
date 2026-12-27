package id.belajarandroid.daftarkontak

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "kontak")
data class Kontak(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nama: String,
    val telepon: String,
    val email: String = ""
) {
    // "Ani Lestari" menjadi "AL", "Budi" menjadi "B".
    val inisial: String
        get() {
            val kata = nama.trim().split(Regex("\\s+"))
            val huruf = if (kata.size > 1) listOf(kata.first(), kata.last()) else kata
            return huruf.joinToString("") { it.take(1) }.uppercase()
        }
}

enum class Galat { NAMA, TELEPON, EMAIL }

fun periksa(kontak: Kontak): Set<Galat> = buildSet {
    if (kontak.nama.isBlank()) add(Galat.NAMA)

    val hanyaTandaNomor = kontak.telepon.all { it.isDigit() || it in "+-() " }
    if (!hanyaTandaNomor || angka(kontak.telepon).length !in 6..15) add(Galat.TELEPON)

    val email = kontak.email
    if (email.isNotEmpty() && !email.matches(Regex("[^@\\s]+@[^@\\s]+\\.[^@\\s]+"))) add(Galat.EMAIL)
}

fun cari(semua: List<Kontak>, kata: String): List<Kontak> {
    val bersih = kata.trim()
    val nomor = if (bersih.any { it.isLetter() }) "" else angka(bersih)
    return semua.filter {
        it.nama.contains(bersih, ignoreCase = true) ||
            (nomor.isNotEmpty() && nomor in angka(it.telepon))
    }
}

// Supaya "08120000" tetap menemukan "0812-0000-0001".
private fun angka(teks: String) = teks.filter { it.isDigit() }
