package id.belajarandroid.latihan

fun main() {
    val harga = mutableMapOf(
        "Kopi" to 15_000,
        "Teh" to 8_000
    )

    println(harga["Kopi"])
    println(harga["Jus"])
    println(harga["Jus"] ?: 0)

    harga["Jus"] = 12_000
    harga["Teh"] = 9_000

    for ((menu, nominal) in harga) {
        println("$menu: Rp$nominal")
    }
}
