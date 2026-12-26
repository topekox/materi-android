package id.belajarandroid.latihan

fun hargaAkhir(harga: Int, diskon: Int = 0): Int {
    return harga - harga * diskon / 100
}

fun main() {
    println(hargaAkhir(50_000))
    println(hargaAkhir(50_000, diskon = 20))
}
