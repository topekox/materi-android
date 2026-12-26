package id.belajarandroid.latihan

fun main() {
    val papan = listOf(
        listOf("X", "O", "X"),
        listOf("O", "X", "O"),
        listOf("O", "X", "X")
    )

    println(papan[0][2])

    for (baris in papan) {
        println(baris.joinToString(" "))
    }
}
