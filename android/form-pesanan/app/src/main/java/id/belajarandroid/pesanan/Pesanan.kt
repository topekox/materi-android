package id.belajarandroid.pesanan

import java.util.Locale

enum class Ukuran(val nama: String, val harga: Int) {
    KECIL("Kecil", 15000),
    SEDANG("Sedang", 18000),
    BESAR("Besar", 22000)
}

const val HARGA_GULA_AREN = 3000
const val HARGA_ES_KRIM = 5000
const val JUMLAH_MAKSIMAL = 10

fun hitungTotal(ukuran: Ukuran, gulaAren: Boolean, esKrim: Boolean, jumlah: Int): Int {
    var satuan = ukuran.harga
    if (gulaAren) satuan += HARGA_GULA_AREN
    if (esKrim) satuan += HARGA_ES_KRIM
    return satuan * jumlah
}

fun namaValid(nama: String): Boolean = nama.isNotBlank()

fun nomorValid(nomor: String): Boolean = nomor.length in 10..13

fun rupiah(angka: Int): String =
    String.format(Locale.forLanguageTag("id-ID"), "Rp%,d", angka)
