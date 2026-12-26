package id.belajarandroid.latihan

fun main() {
    val kalimat = "saya belajar kotlin dan saya suka kotlin"
    val jumlah = mutableMapOf<String, Int>()

    for (kata in kalimat.split(" ")) {
        jumlah[kata] = (jumlah[kata] ?: 0) + 1
    }

    println(jumlah)
}
