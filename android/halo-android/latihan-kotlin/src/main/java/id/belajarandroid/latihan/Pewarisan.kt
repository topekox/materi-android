package id.belajarandroid.latihan

open class Karyawan(val nama: String) {
    open fun tugas() = "Bekerja"
}

class Programmer(nama: String, val bahasa: String) : Karyawan(nama) {
    override fun tugas() = "Menulis kode $bahasa"
}

class Desainer(nama: String) : Karyawan(nama) {
    override fun tugas() = "Merancang tampilan"
}

fun main() {
    val tim = listOf(
        Programmer("Ani", "Kotlin"),
        Desainer("Budi"),
        Karyawan("Citra")
    )

    for (orang in tim) {
        println("${orang.nama}: ${orang.tugas()}")
    }
}
