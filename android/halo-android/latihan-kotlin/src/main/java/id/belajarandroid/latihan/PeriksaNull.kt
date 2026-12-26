package id.belajarandroid.latihan

fun tampilkanPanjang(teks: String?) {
    if (teks != null) {
        println("Panjang: ${teks.length}")
    } else {
        println("Tidak ada teks")
    }
}

fun main() {
    tampilkanPanjang("Kotlin")
    tampilkanPanjang(null)
}
