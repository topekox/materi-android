package id.belajarandroid.latihan

abstract class Bentuk(val nama: String) {
    abstract fun luas(): Double

    fun tampilkan() {
        println("Luas $nama: ${luas()}")
    }
}

class Persegi(private val sisi: Double) : Bentuk("persegi") {
    override fun luas() = sisi * sisi
}

class Segitiga(private val alas: Double, private val tinggi: Double) : Bentuk("segitiga") {
    override fun luas() = alas * tinggi / 2
}

fun main() {
    Persegi(4.0).tampilkan()
    Segitiga(6.0, 3.0).tampilkan()
}
