package id.belajarandroid.latihan

fun main() {
    print("Nomor hari (1-7): ")
    val nomor = readln().toInt()

    val jenis = when (nomor) {
        1, 2, 3, 4, 5 -> "Hari kerja"
        6, 7 -> "Akhir pekan"
        else -> "Nomor tidak dikenal"
    }

    println(jenis)
}
