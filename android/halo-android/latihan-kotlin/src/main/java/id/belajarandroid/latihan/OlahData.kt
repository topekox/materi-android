package id.belajarandroid.latihan

fun main() {
    val nilai = listOf(75, 90, 60, 85)

    println(nilai.filter { it >= 75 })
    println(nilai.map { it + 5 })
    println(nilai.sorted())
    println(nilai.sortedDescending())
    println(nilai.any { it < 70 })
    println(nilai.count { it >= 75 })
    println(nilai.sum())
    println(nilai.average())
    println(nilai.maxOrNull())

    val hasil = nilai
        .filter { it >= 75 }
        .sortedDescending()
        .joinToString(" > ")
    println(hasil)
}
