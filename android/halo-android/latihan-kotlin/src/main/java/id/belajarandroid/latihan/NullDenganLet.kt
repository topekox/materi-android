package id.belajarandroid.latihan

fun main() {
    val email: String? = "budi@example.com"
    val telepon: String? = null

    email?.let { println("Kirim email ke $it") }
    telepon?.let { println("Telepon $it") }

    println("Selesai")
}
