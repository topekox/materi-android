package id.belajarandroid.latihan

fun main() {
    val nama = listOf("Budi", "Citra", "Ani", "Dewangga")
    println(nama.filter { it.length > 4 }.sorted())
}
