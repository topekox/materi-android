package id.belajarandroid.latihan

fun main() {
    print("Umur: ")
    val umur = readln().toInt()

    val kategori = when {
        umur < 0 -> "Umur tidak valid"
        umur <= 12 -> "Anak"
        umur <= 17 -> "Remaja"
        else -> "Dewasa"
    }

    println(kategori)
}
