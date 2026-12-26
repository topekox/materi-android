package id.belajarandroid.latihan

fun main() {
    print("Siapa namamu? ")
    val nama = readln()

    print("Berapa umurmu? ")
    val umur = readln().toInt()

    println("$nama, tahun depan umurmu ${umur + 1} tahun.")
}
