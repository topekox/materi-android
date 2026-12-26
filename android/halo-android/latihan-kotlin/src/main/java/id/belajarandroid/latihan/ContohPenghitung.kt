package id.belajarandroid.latihan

class Penghitung {
    var nilai = 0
        private set

    fun tambah() {
        nilai++
    }

    fun reset() {
        nilai = 0
    }
}

fun main() {
    val penghitung = Penghitung()
    penghitung.tambah()
    penghitung.tambah()
    println(penghitung.nilai)

    penghitung.reset()
    println(penghitung.nilai)
}
