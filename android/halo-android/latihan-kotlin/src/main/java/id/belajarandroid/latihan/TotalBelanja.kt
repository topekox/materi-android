package id.belajarandroid.latihan

const val ONGKOS_KIRIM = 10_000

fun main() {
    print("Nama barang: ")
    val barang = readln()

    print("Harga: ")
    val harga = readln().toInt()

    print("Jumlah: ")
    val jumlah = readln().toInt()

    val total = harga * jumlah + ONGKOS_KIRIM
    println("Total untuk $barang: Rp$total")
}
