package id.belajarandroid.latihan

data class Kontak(val nama: String, val telepon: String)

class KontakBiasa(val nama: String, val telepon: String)

fun main() {
    val budi = Kontak("Budi", "0800-1111")
    println(budi)
    println(budi == Kontak("Budi", "0800-1111"))
    println(KontakBiasa("Budi", "0800-1111") == KontakBiasa("Budi", "0800-1111"))

    val nomorBaru = budi.copy(telepon = "0800-2222")
    println(nomorBaru)

    val (nama, telepon) = nomorBaru
    println("$nama - $telepon")
}
