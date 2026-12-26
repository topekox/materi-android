package id.belajarandroid.latihan

class Kucing(val nama: String, var umur: Int) {
    fun perkenalan() {
        println("Aku $nama, umurku $umur tahun.")
    }

    fun ulangTahun() {
        umur++
    }
}

fun main() {
    val milo = Kucing("Milo", 2)
    val luna = Kucing("Luna", 5)

    milo.ulangTahun()
    milo.perkenalan()
    luna.perkenalan()
}
