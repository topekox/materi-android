package id.belajarandroid.latihan

fun main() {
    val rahasia = (1..10).random()
    var percobaan = 0
    var tebakan: Int

    do {
        print("Tebak angka 1-10: ")
        tebakan = readln().toInt()
        percobaan++

        when {
            tebakan < rahasia -> println("Terlalu kecil")
            tebakan > rahasia -> println("Terlalu besar")
            else -> println("Benar! Percobaan: $percobaan")
        }
    } while (tebakan != rahasia)
}
