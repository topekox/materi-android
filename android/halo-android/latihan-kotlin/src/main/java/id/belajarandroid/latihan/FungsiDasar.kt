package id.belajarandroid.latihan

fun sapa(nama: String) {
    println("Halo, $nama!")
}

fun luasPersegi(sisi: Int): Int {
    return sisi * sisi
}

fun kelilingPersegi(sisi: Int) = 4 * sisi

fun main() {
    sapa("Budi")
    sapa("Ani")

    val luas = luasPersegi(5)
    println("Luas: $luas")
    println("Keliling: ${kelilingPersegi(5)}")
}
