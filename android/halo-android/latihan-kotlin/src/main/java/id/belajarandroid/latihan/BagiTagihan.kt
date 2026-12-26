package id.belajarandroid.latihan

fun main() {
    print("Total tagihan: ")
    val total = readln().toInt()

    print("Jumlah orang: ")
    val orang = readln().toInt()

    println("Per orang: Rp${total / orang}")
    println("Sisa: Rp${total % orang}")
}
