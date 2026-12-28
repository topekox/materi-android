package id.belajarandroid.restoran

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.serialization.Serializable

enum class Peran { DAPUR, KASIR }

@Serializable
data class Masuk(val pin: String)

@Serializable
data class HasilMasuk(val token: String, val peran: Peran)

@Serializable
data class UbahStatus(val status: Status)

@Serializable
data class UbahMenu(val tersedia: Boolean)

@Serializable
data class Pembayaran(val meja: Int, val idPesanan: List<String>, val uang: Long)

@Serializable
data class Struk(val meja: Int, val total: Long, val uang: Long, val kembalian: Long)

/** Semua pesanan satu meja yang siap dibayar bersama. */
data class Tagihan(val meja: Int, val pesanan: List<Pesanan>, val belumDihidangkan: Int) {
    val total: Long get() = pesanan.sumOf { it.total }
}

fun susunTagihan(semua: List<Pesanan>): List<Tagihan> =
    semua.groupBy { it.meja }.toSortedMap().mapNotNull { (meja, pesanan) ->
        val (siapDibayar, belum) = pesanan.partition { it.status == Status.DIHIDANGKAN }
        if (siapDibayar.isEmpty()) null else Tagihan(meja, siapDibayar, belum.size)
    }

/** Uang pas, lalu dibulatkan ke atas ke kelipatan 50 ribu dan 100 ribu. */
fun pilihanUang(total: Long): List<Long> =
    listOf(total, bulatkan(total, 50_000), bulatkan(total, 100_000)).distinct()

private fun bulatkan(jumlah: Long, kelipatan: Long): Long =
    (jumlah + kelipatan - 1) / kelipatan * kelipatan

fun jam(waktu: Long): String =
    SimpleDateFormat("HH.mm", Locale.forLanguageTag("id-ID")).format(Date(waktu))
