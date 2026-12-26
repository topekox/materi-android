package id.belajarandroid.latihan

fun main() {
    val belanja = mutableListOf("Beras", "Telur")

    belanja.add("Susu")
    belanja[1] = "Telur ayam"
    belanja.remove("Beras")

    println(belanja)
}
