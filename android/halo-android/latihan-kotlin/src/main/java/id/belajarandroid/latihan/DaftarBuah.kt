package id.belajarandroid.latihan

fun main() {
    val buah = listOf("Apel", "Mangga", "Jeruk")

    println(buah)
    println(buah[0])
    println(buah.last())
    println("Jumlah: ${buah.size}")
    println("Mangga" in buah)

    for (nama in buah) {
        println("- $nama")
    }

    for ((nomor, nama) in buah.withIndex()) {
        println("${nomor + 1}. $nama")
    }
}
