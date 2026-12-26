package id.belajarandroid.latihan

fun main() {
    print("Angka: ")
    val angka = readln().toInt()

    for (i in 1..10) {
        println("$angka x $i = ${angka * i}")
    }
}
