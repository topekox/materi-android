package id.belajarandroid.latihan

fun main() {
    print("Jumlah detik: ")
    val totalDetik = readln().toInt()

    val jam = totalDetik / 3600
    val menit = totalDetik % 3600 / 60
    val detik = totalDetik % 60

    println("$jam jam $menit menit $detik detik")
}
