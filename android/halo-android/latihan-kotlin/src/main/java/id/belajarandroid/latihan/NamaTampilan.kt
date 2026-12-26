package id.belajarandroid.latihan

fun namaTampilan(nama: String?): String {
    return nama ?: "Tamu"
}

fun main() {
    println(namaTampilan("Budi"))
    println(namaTampilan(null))
}
