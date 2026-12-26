package id.belajarandroid.kedai

import java.util.Locale

data class Menu(
    val nama: String,
    val harga: Int,
    val tersedia: Boolean = true
)

val contohMenu = listOf(
    Menu(nama = "Kopi Susu", harga = 18000),
    Menu(nama = "Teh Tarik", harga = 15000),
    Menu(nama = "Roti Bakar", harga = 20000, tersedia = false)
)

fun rupiah(angka: Int): String =
    String.format(Locale.forLanguageTag("id-ID"), "Rp%,d", angka)
