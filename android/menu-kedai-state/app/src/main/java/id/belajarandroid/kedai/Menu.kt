package id.belajarandroid.kedai

import java.util.Locale

data class Menu(
    val id: Int,
    val nama: String,
    val harga: Int,
    val tersedia: Boolean = true
)

val contohMenu = listOf(
    Menu(id = 1, nama = "Kopi Susu", harga = 18000),
    Menu(id = 2, nama = "Teh Tarik", harga = 15000),
    Menu(id = 3, nama = "Roti Bakar", harga = 20000, tersedia = false)
)

fun rupiah(angka: Int): String =
    String.format(Locale.forLanguageTag("id-ID"), "Rp%,d", angka)
