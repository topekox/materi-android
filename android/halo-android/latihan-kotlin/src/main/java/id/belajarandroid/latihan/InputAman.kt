package id.belajarandroid.latihan

fun main() {
    print("Berapa umurmu? ")
    val umur = readln().toIntOrNull()

    if (umur == null) {
        println("Umur harus berupa angka.")
    } else {
        println("Tahun depan umurmu ${umur + 1} tahun.")
    }
}
