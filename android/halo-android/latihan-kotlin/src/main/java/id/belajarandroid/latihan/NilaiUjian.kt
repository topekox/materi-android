package id.belajarandroid.latihan

fun main() {
    print("Nilai ujian: ")
    val nilai = readln().toInt()

    if (nilai >= 85) {
        println("Sangat baik")
    } else if (nilai >= 70) {
        println("Lulus")
    } else {
        println("Belum lulus")
    }
}
