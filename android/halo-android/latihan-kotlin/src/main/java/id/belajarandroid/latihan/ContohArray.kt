package id.belajarandroid.latihan

fun main() {
    val angka = arrayOf(5, 3, 8)
    angka[0] = 10

    println(angka.size)
    println(angka.joinToString())

    angka.sort()
    println(angka.joinToString())
}
