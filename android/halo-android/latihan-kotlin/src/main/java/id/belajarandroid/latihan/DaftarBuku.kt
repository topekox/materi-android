package id.belajarandroid.latihan

data class Buku(val judul: String, val halaman: Int, val selesai: Boolean = false)

fun main() {
    val daftar = listOf(
        Buku("Belajar Kotlin", 250, selesai = true),
        Buku("Dasar Android", 400),
        Buku("Resep Harian", 120, selesai = true)
    )

    println(daftar.filter { it.selesai }.map { it.judul })
    println("Total halaman: ${daftar.sumOf { it.halaman }}")
}
