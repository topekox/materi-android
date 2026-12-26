package id.belajarandroid.latihan

fun mintaAngka(pesan: String): Int {
    while (true) {
        print(pesan)
        val angka = readln().toIntOrNull()
        if (angka != null) return angka
        println("Masukkan angka yang benar.")
    }
}

fun main() {
    val panjang = mintaAngka("Panjang: ")
    val lebar = mintaAngka("Lebar: ")
    println("Luas: ${panjang * lebar}")
}
