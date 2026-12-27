package id.belajarandroid.tugas

import java.util.TimeZone

/** Urutannya di sini adalah urutan tampilnya di layar. */
enum class Kelompok(val nama: String) {
    TERLAMBAT("Terlambat"),
    HARI_INI("Hari ini"),
    NANTI("Akan datang"),
    BEBAS("Tanpa tenggat"),
    SELESAI("Selesai")
}

fun kelompokkan(
    daftar: List<Tugas>,
    sekarang: Long,
    zona: TimeZone = TimeZone.getDefault()
): Map<Kelompok, List<Tugas>> =
    daftar.groupBy { it.kelompok(sekarang, zona) }.toSortedMap()

private fun Tugas.kelompok(sekarang: Long, zona: TimeZone): Kelompok = when {
    selesai -> Kelompok.SELESAI
    tenggat == null -> Kelompok.BEBAS
    tenggat <= sekarang -> Kelompok.TERLAMBAT
    hariKe(tenggat, zona) == hariKe(sekarang, zona) -> Kelompok.HARI_INI
    else -> Kelompok.NANTI
}
