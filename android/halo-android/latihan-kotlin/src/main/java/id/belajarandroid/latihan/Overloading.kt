package id.belajarandroid.latihan

fun gabung(a: Int, b: Int) = a + b

fun gabung(a: String, b: String) = "$a $b"

fun main() {
    println(gabung(2, 3))
    println(gabung("Belajar", "Kotlin"))
}
