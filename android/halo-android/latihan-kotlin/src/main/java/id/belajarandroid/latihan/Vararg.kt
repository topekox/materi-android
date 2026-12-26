package id.belajarandroid.latihan

fun jumlahkan(vararg angka: Int): Int {
    var total = 0
    for (nilai in angka) {
        total += nilai
    }
    return total
}

fun main() {
    println(jumlahkan(1, 2))
    println(jumlahkan(10, 20, 30, 40))
    println(jumlahkan())
}
