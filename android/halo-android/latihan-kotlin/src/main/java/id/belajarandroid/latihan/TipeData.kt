package id.belajarandroid.latihan

fun main() {
    val nama: String = "Budi"
    val inisial: Char = 'B'
    val umur: Int = 20
    val pendudukDunia: Long = 8_000_000_000
    val tinggi: Double = 170.5
    val berat: Float = 60.5f
    val pelajar: Boolean = true

    println("Nama: $nama ($inisial)")
    println("Umur: $umur")
    println("Penduduk dunia: $pendudukDunia")
    println("Tinggi: $tinggi, berat: $berat")
    println("Pelajar: $pelajar")

    val kota = "Bandung"
    println(kota::class.simpleName)
    println(umur::class.simpleName)
}
