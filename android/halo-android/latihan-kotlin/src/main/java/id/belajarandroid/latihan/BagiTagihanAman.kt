package id.belajarandroid.latihan

fun main() {
    val total = mintaAngka("Total tagihan: ")
    val orang = mintaAngka("Jumlah orang: ")

    if (orang > 0) {
        println("Per orang: Rp${total / orang}")
        println("Sisa: Rp${total % orang}")
    } else {
        println("Jumlah orang harus lebih dari 0.")
    }
}
