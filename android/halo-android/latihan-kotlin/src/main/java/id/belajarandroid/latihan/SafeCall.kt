package id.belajarandroid.latihan

fun main() {
    val kota: String? = "Bandung"
    val alamat: String? = null

    println(kota?.length)
    println(alamat?.length)

    println(kota?.uppercase() ?: "Belum diisi")
    println(alamat?.uppercase() ?: "Belum diisi")
}
