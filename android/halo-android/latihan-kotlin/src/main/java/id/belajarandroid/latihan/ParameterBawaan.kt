package id.belajarandroid.latihan

fun buatPesanan(menu: String, jumlah: Int = 1, pedas: Boolean = false) {
    val rasa = if (pedas) "pedas" else "tidak pedas"
    println("$jumlah $menu, $rasa")
}

fun main() {
    buatPesanan("Nasi goreng")
    buatPesanan("Mi ayam", 2)
    buatPesanan("Bakso", pedas = true)
    buatPesanan(menu = "Soto", pedas = true, jumlah = 3)
}
